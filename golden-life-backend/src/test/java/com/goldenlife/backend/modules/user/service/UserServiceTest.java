package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.DuplicateUserException;
import com.goldenlife.backend.modules.user.mapper.CustomerProfileMapper;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.impl.UserServiceImpl;
import com.goldenlife.backend.modules.user.service.impl.UserValidationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserAuditService auditService;

    private UserServiceImpl userService;
    private CustomerRegistrationRequest validRequest;
    private Role customerRole;

    @BeforeEach
    void setUp() {
        UserValidationService validationService = new UserValidationServiceImpl(userRepository);
        userService = new UserServiceImpl(
                userRepository,
                roleRepository,
                userRoleRepository,
                customerProfileRepository,
                passwordEncoder,
                new UserMapper(),
                new CustomerProfileMapper(),
                validationService,
                auditService
        );

        validRequest = new CustomerRegistrationRequest(
                "  Venkat   Chowdary ",
                "Venkat@Example.COM ",
                "9876543210",
                "StrongPassword123!"
        );

        customerRole = new Role(1L, "CUSTOMER");
    }

    @Test
    @DisplayName("Should normalize inputs, hash password, assign CUSTOMER role, and create profile")
    void registerCustomer_Success() {
        when(userRepository.existsByMobileNumber("9876543210")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("venkat@example.com")).thenReturn(false);
        when(roleRepository.findByRoleName("CUSTOMER")).thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode("StrongPassword123!")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRoleRepository.save(any(UserRole.class))).thenAnswer(inv -> inv.getArgument(0));
        when(customerProfileRepository.save(any(CustomerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomerRegistrationResponse actual = userService.registerCustomer(validRequest);

        assertThat(actual).isNotNull();
        assertThat(actual.fullName()).isEqualTo("Venkat Chowdary");
        assertThat(actual.email()).isEqualTo("venkat@example.com");
        assertThat(actual.mobileNumber()).isEqualTo("9876543210");
        assertThat(actual.accountStatus()).isEqualTo(UserStatus.PENDING_VERIFICATION);

        verify(passwordEncoder).encode("StrongPassword123!");
        verify(userRepository).saveAndFlush(argThat(u ->
                "$2a$10$hashedPassword".equals(u.getPasswordHash())
                        && !u.isEmailVerified()
                        && !u.isMobileVerified()
        ));
        verify(userRoleRepository).save(any(UserRole.class));
        verify(customerProfileRepository).save(any(CustomerProfile.class));
        verify(auditService).recordEvent(any(), eq("USER_REGISTERED"), anyString(), eq("USER"), any());
    }

    @Test
    @DisplayName("Should throw DuplicateUserException when mobile number already exists")
    void registerCustomer_DuplicateMobile_ThrowsException() {
        when(userRepository.existsByMobileNumber("9876543210")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerCustomer(validRequest))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessageContaining("Mobile number is already registered");

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    @DisplayName("Should throw DuplicateUserException when email already exists")
    void registerCustomer_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByMobileNumber("9876543210")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("venkat@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerCustomer(validRequest))
                .isInstanceOf(DuplicateUserException.class)
                .hasMessageContaining("Email address is already registered");

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    @DisplayName("Should translate concurrent DB unique constraint race into DuplicateUserException")
    void registerCustomer_ConcurrentRace_ThrowsDuplicateUserException() {
        when(userRepository.existsByMobileNumber("9876543210")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("venkat@example.com")).thenReturn(false);
        when(roleRepository.findByRoleName("CUSTOMER")).thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class))).thenThrow(new DataIntegrityViolationException("Duplicate"));

        assertThatThrownBy(() -> userService.registerCustomer(validRequest))
                .isInstanceOf(DuplicateUserException.class);
    }
}
