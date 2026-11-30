package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationResponse;
import com.goldenlife.backend.modules.user.dto.response.CustomerProfileResponse;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.exception.DuplicateUserException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.CustomerProfileMapper;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.CustomerProfileRepository;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final CustomerProfileMapper profileMapper;
    private final UserValidationService validationService;
    private final UserAuditService auditService;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            CustomerProfileRepository customerProfileRepository,
            PasswordEncoder passwordEncoder,
            UserMapper userMapper,
            CustomerProfileMapper profileMapper,
            UserValidationService validationService,
            UserAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.profileMapper = profileMapper;
        this.validationService = validationService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public CustomerRegistrationResponse registerCustomer(CustomerRegistrationRequest request) {
        validationService.validateRegistrationInput(request);

        String normalizedName = validationService.normalizeName(request.fullName());
        String normalizedMobile = validationService.normalizeAndValidateMobile(request.mobileNumber());
        String normalizedEmail = validationService.normalizeEmail(request.email());

        log.info("Processing customer registration for mobile ending in {}",
                normalizedMobile.substring(Math.max(0, normalizedMobile.length() - 4)));

        validationService.validateUniqueNewUser(normalizedMobile, normalizedEmail);

        Role customerRole = roleRepository.findByRoleName(UserConstants.DEFAULT_CUSTOMER_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Default role '" + UserConstants.DEFAULT_CUSTOMER_ROLE + "' not found in database."
                ));

        String encodedPassword = passwordEncoder.encode(request.password());
        CustomerRegistrationRequest normalizedRequest = new CustomerRegistrationRequest(
                normalizedName,
                normalizedEmail,
                normalizedMobile,
                request.password()
        );

        User savedUser;
        try {
            User user = userMapper.toEntity(normalizedRequest, encodedPassword);
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Concurrent duplicate registration conflict for mobile/email");
            throw new DuplicateUserException("An account with this mobile number or email already exists");
        }

        userRoleRepository.save(new UserRole(savedUser, customerRole));
        customerProfileRepository.save(new CustomerProfile(savedUser));

        auditService.recordEvent(
                savedUser,
                UserConstants.ACTIVITY_USER_REGISTERED,
                "Customer registered with PENDING_VERIFICATION status",
                "USER",
                savedUser.getUserId() != null ? savedUser.getUserId().toString() : null
        );

        log.info("Customer successfully registered with userId={}", savedUser.getUserId());
        return userMapper.toRegistrationResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(userId).orElse(null);
        return profileMapper.toResponse(user, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getUserByMobileNumber(String mobileNumber) {
        String normalizedMobile = validationService.normalizeAndValidateMobile(mobileNumber);
        User user = userRepository.findByMobileNumber(normalizedMobile)
                .orElseThrow(() -> new UserNotFoundException("User not found with mobile number"));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(user.getUserId()).orElse(null);
        return profileMapper.toResponse(user, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileResponse getUserByEmail(String email) {
        String normalizedEmail = validationService.normalizeEmail(email);
        if (normalizedEmail == null) {
            throw new UserNotFoundException("Email cannot be blank");
        }
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + normalizedEmail));
        CustomerProfile profile = customerProfileRepository.findByUser_UserId(user.getUserId()).orElse(null);
        return profileMapper.toResponse(user, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByMobileNumber(String mobileNumber) {
        String normalizedMobile = validationService.normalizeAndValidateMobile(mobileNumber);
        return userRepository.existsByMobileNumber(normalizedMobile);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        String normalizedEmail = validationService.normalizeEmail(email);
        return normalizedEmail != null && userRepository.existsByEmailIgnoreCase(normalizedEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatusResponse getAccountStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return userMapper.toUserStatusResponse(user);
    }
}
