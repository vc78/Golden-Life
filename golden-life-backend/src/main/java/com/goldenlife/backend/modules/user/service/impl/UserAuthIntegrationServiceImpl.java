package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import com.goldenlife.backend.modules.user.service.UserRolePermissionService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.Optional;

@Service
public class UserAuthIntegrationServiceImpl implements UserAuthIntegrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRolePermissionService rolePermissionService;
    private final UserValidationService validationService;
    private final UserMapper userMapper;
    private final UserAuditService auditService;

    public UserAuthIntegrationServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            UserRolePermissionService rolePermissionService,
            UserValidationService validationService,
            UserMapper userMapper,
            UserAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionService = rolePermissionService;
        this.validationService = validationService;
        this.userMapper = userMapper;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserSnapshot> findByMobileNumber(String mobileNumber) {
        String normalized = UserInputNormalizer.normalizeMobileNumber(mobileNumber);
        if (!UserInputNormalizer.isValidIndianMobile(normalized)) {
            return Optional.empty();
        }
        return userRepository.findByMobileNumber(normalized).map(this::toSnapshot);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserSnapshot> findByEmail(String email) {
        String normalized = validationService.normalizeEmail(email);
        if (normalized == null) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(normalized).map(this::toSnapshot);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserSnapshot> findByLoginIdentifier(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        if (identifier.contains("@")) {
            return findByEmail(identifier);
        }
        return findByMobileNumber(identifier);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuthUserSnapshot> findByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId).map(this::toSnapshot);
    }

    @Override
    @Transactional
    public UserStatusResponse markMobileVerified(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        validationService.validateUserNotBlocked(user);

        user.setMobileVerified(true);
        if (user.getAccountStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setAccountStatus(UserStatus.ACTIVE);
            auditService.recordAccountStatusChange(
                    user,
                    null,
                    UserStatus.PENDING_VERIFICATION,
                    UserStatus.ACTIVE,
                    "Mobile number verified"
            );
        }
        User saved = userRepository.save(user);
        auditService.recordEvent(saved, "MOBILE_VERIFIED", "Mobile number verified", "USER", saved.getUserId().toString());
        return userMapper.toUserStatusResponse(saved);
    }

    @Override
    @Transactional
    public UserStatusResponse markEmailVerified(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        validationService.validateUserNotBlocked(user);

        user.setEmailVerified(true);
        if (user.getAccountStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setAccountStatus(UserStatus.ACTIVE);
            auditService.recordAccountStatusChange(
                    user,
                    null,
                    UserStatus.PENDING_VERIFICATION,
                    UserStatus.ACTIVE,
                    "Email address verified"
            );
        }
        User saved = userRepository.save(user);
        auditService.recordEvent(saved, "EMAIL_VERIFIED", "Email address verified", "USER", saved.getUserId().toString());
        return userMapper.toUserStatusResponse(saved);
    }

    @Override
    @Transactional
    public AuthUserSnapshot findOrCreateGoogleUser(String email, String fullName, boolean emailVerified) {
        if (!emailVerified) {
            throw new BusinessRuleException("Google account email must be verified before signing in.");
        }
        String normalizedEmail = validationService.normalizeEmail(email);
        if (normalizedEmail == null || normalizedEmail.isBlank()) {
            throw new BusinessRuleException("Google account did not provide a valid email address.");
        }

        Optional<User> existingOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);
        if (existingOpt.isPresent()) {
            User existing = existingOpt.get();
            if (existing.getPasswordHash() != null && !existing.isEmailVerified()) {
                throw new BusinessRuleException(
                        "An account with this email already exists with an unverified email. Please verify your email or log in with password."
                );
            }
            return toSnapshot(existing);
        }

        User user = new User();
        String safeName = (fullName != null && !fullName.isBlank())
                ? fullName.trim()
                : normalizedEmail.substring(0, normalizedEmail.indexOf('@'));
        user.setFullName(safeName.length() > 150 ? safeName.substring(0, 150) : safeName);
        user.setEmail(normalizedEmail);
        user.setMobileNumber(generateGooglePlaceholderMobile(normalizedEmail));
        user.setPasswordHash(null);
        user.setAccountStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setMobileVerified(false);
        User saved = userRepository.save(user);

        Role customerRole = roleRepository.findByRoleName("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException("Default CUSTOMER role not found in database."));
        userRoleRepository.save(new UserRole(saved, customerRole));

        auditService.recordEvent(saved, "GOOGLE_REGISTERED", "Customer registered via Google Sign-In", "USER", saved.getUserId().toString());
        return toSnapshot(saved);
    }

    private String generateGooglePlaceholderMobile(String email) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(email.getBytes(StandardCharsets.UTF_8));
            String hex = HexFormat.of().formatHex(digest);
            String candidate = "G" + hex.substring(0, 14);
            int attempt = 0;
            while (userRepository.existsByMobileNumber(candidate)) {
                attempt++;
                candidate = "G" + attempt + hex.substring(0, 14 - String.valueOf(attempt).length());
            }
            return candidate;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private AuthUserSnapshot toSnapshot(User user) {
        return new AuthUserSnapshot(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.getPasswordHash(),
                user.getAccountStatus(),
                user.isEmailVerified(),
                user.isMobileVerified(),
                new LinkedHashSet<>(rolePermissionService.getRoleNames(user.getUserId())),
                new LinkedHashSet<>(rolePermissionService.getPermissionNames(user.getUserId()))
        );
    }
}
