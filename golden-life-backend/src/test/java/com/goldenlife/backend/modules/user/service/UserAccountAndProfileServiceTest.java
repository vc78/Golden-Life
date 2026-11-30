package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.AdminUserStatusUpdateRequest;
import com.goldenlife.backend.modules.user.dto.request.CustomerProfileUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.enums.Gender;
import com.goldenlife.backend.modules.user.exception.InvalidUserStatusException;
import com.goldenlife.backend.modules.user.mapper.CustomerProfileMapper;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.impl.UserAccountServiceImpl;
import com.goldenlife.backend.modules.user.service.impl.UserProfileServiceImpl;
import com.goldenlife.backend.modules.user.service.impl.UserValidationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAccountAndProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private UserAuditService auditService;

    private UserProfileServiceImpl profileService;
    private UserAccountServiceImpl accountService;
    private User user;
    private CustomerProfile profile;

    @BeforeEach
    void setUp() {
        UserValidationService validationService = new UserValidationServiceImpl(userRepository);
        profileService = new UserProfileServiceImpl(
                userRepository,
                customerProfileRepository,
                new CustomerProfileMapper(),
                validationService,
                auditService
        );
        accountService = new UserAccountServiceImpl(
                userRepository,
                new UserMapper(),
                validationService,
                auditService
        );

        user = new User();
        ReflectionTestUtils.setField(user, "userId", 15L);
        user.setFullName("Ramesh Kumar");
        user.setEmail("ramesh@example.com");
        user.setMobileNumber("9876543211");
        user.setEmailVerified(true);
        user.setMobileVerified(true);
        user.setAccountStatus(UserStatus.ACTIVE);

        profile = new CustomerProfile(user);
        ReflectionTestUtils.setField(profile, "customerId", 150L);
    }

    @Test
    @DisplayName("Changing email resets emailVerified flag while keeping mobileVerified intact")
    void updateProfile_EmailChangeResetsEmailVerified() {
        CustomerProfileUpdateRequest request = new CustomerProfileUpdateRequest(
                null,
                "NEW.Ramesh@Example.com",
                null,
                Gender.MALE,
                null,
                null,
                "Telugu",
                "Merchant"
        );

        when(userRepository.findById(15L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndUserIdNot("new.ramesh@example.com", 15L)).thenReturn(false);
        when(customerProfileRepository.findByUser_UserId(15L)).thenReturn(Optional.of(profile));
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(customerProfileRepository.save(any(CustomerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomerProfileResponse updated = profileService.updateCustomerProfile(15L, request);

        assertThat(updated.email()).isEqualTo("new.ramesh@example.com");
        assertThat(updated.emailVerified()).isFalse();
        assertThat(updated.mobileVerified()).isTrue();
        assertThat(updated.preferredLanguage()).isEqualTo("Telugu");
    }

    @Test
    @DisplayName("Blocked user cannot update profile or self-deactivate")
    void blockedUser_CannotModifyProfile() {
        user.setAccountStatus(UserStatus.BLOCKED);
        when(userRepository.findById(15L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> profileService.updateCustomerProfile(
                15L,
                new CustomerProfileUpdateRequest("New Name", null, null, null, null, null, null, null)
        )).isInstanceOf(InvalidUserStatusException.class);

        assertThatThrownBy(() -> accountService.deactivateCustomerAccount(15L, "Leave"))
                .isInstanceOf(InvalidUserStatusException.class);
    }

    @Test
    @DisplayName("Pending user cannot activate before mobile or email verification")
    void activateAfterVerification_RequiresVerifiedChannel() {
        user.setAccountStatus(UserStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setMobileVerified(false);

        when(userRepository.findById(15L)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> accountService.activateAfterVerification(15L))
                .isInstanceOf(InvalidUserStatusException.class);
    }

    @Test
    @DisplayName("Admin can block active user and restore blocked user")
    void adminStatusTransition_BlockAndRestore() {
        User admin = new User();
        ReflectionTestUtils.setField(admin, "userId", 1L);

        when(userRepository.findById(15L)).thenReturn(Optional.of(user));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserStatusResponse blocked = accountService.updateAccountStatusByAdmin(
                1L, 15L, new AdminUserStatusUpdateRequest(UserStatus.BLOCKED, "Fraud review")
        );
        assertThat(blocked.accountStatus()).isEqualTo(UserStatus.BLOCKED);

        UserStatusResponse restored = accountService.updateAccountStatusByAdmin(
                1L, 15L, new AdminUserStatusUpdateRequest(UserStatus.ACTIVE, "Cleared after review")
        );
        assertThat(restored.accountStatus()).isEqualTo(UserStatus.ACTIVE);
    }
}
