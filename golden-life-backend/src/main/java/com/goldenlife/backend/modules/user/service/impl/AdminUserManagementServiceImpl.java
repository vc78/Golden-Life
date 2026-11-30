package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.AdminCreateRequest;
import com.goldenlife.backend.modules.user.dto.request.AdminPasswordResetRequest;
import com.goldenlife.backend.modules.user.dto.response.AdminUserDetailResponse;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.AdminUserManagementService;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserQueryService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import com.goldenlife.backend.modules.user.validation.UserInputNormalizer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class AdminUserManagementServiceImpl implements AdminUserManagementService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserValidationService validationService;
    private final UserAuditService auditService;
    private final UserQueryService userQueryService;

    public AdminUserManagementServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            UserValidationService validationService,
            UserAuditService auditService,
            UserQueryService userQueryService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.validationService = validationService;
        this.auditService = auditService;
        this.userQueryService = userQueryService;
    }

    @Override
    @Transactional
    public AdminUserDetailResponse createAdminUser(Long actorUserId, AdminCreateRequest request) {
        String normalizedEmail = validationService.normalizeEmail(request.email());
        String normalizedMobile = UserInputNormalizer.normalizeMobileNumber(request.mobileNumber());
        if (!UserInputNormalizer.isValidIndianMobile(normalizedMobile)) {
            throw new BusinessRuleException("Invalid mobile number format");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email is already registered: " + normalizedEmail);
        }
        if (userRepository.existsByMobileNumber(normalizedMobile)) {
            throw new DuplicateResourceException("Mobile number is already registered: " + normalizedMobile);
        }

        Set<Role> resolvedRoles = new LinkedHashSet<>();
        for (String roleName : request.roleNames()) {
            if (roleName == null || roleName.isBlank()) {
                continue;
            }
            String normalizedRole = roleName.trim().toUpperCase();
            if ("SUPER_ADMIN".equals(normalizedRole)) {
                throw new BusinessRuleException("SUPER_ADMIN role cannot be assigned via admin creation endpoint");
            }
            Role role = roleRepository.findByRoleName(normalizedRole)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + normalizedRole));
            if (!role.isActive()) {
                throw new BusinessRuleException("Role is inactive: " + normalizedRole);
            }
            resolvedRoles.add(role);
        }
        if (resolvedRoles.isEmpty()) {
            throw new BusinessRuleException("At least one valid operational role is required");
        }

        User admin = new User();
        admin.setFullName(request.fullName().trim());
        admin.setEmail(normalizedEmail);
        admin.setMobileNumber(normalizedMobile);
        admin.setPasswordHash(passwordEncoder.encode(request.initialPassword()));
        admin.setAccountStatus(UserStatus.ACTIVE);
        admin.setEmailVerified(true);
        admin.setMobileVerified(true);

        User saved = userRepository.save(admin);
        for (Role role : resolvedRoles) {
            userRoleRepository.save(new UserRole(saved, role));
        }

        auditService.recordEvent(
                saved,
                "ADMIN_CREATED",
                "Admin user created by actorUserId=" + actorUserId + " with roles="
                        + resolvedRoles.stream().map(Role::getRoleName).toList(),
                "USER",
                saved.getUserId().toString()
        );
        return userQueryService.getAdminUserDetail(saved.getUserId());
    }

    @Override
    @Transactional
    public void resetUserPasswordByAdmin(Long actorUserId, Long targetUserId, AdminPasswordResetRequest request) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + targetUserId));
        target.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(target);

        String reason = request.reason() != null && !request.reason().isBlank()
                ? request.reason().trim()
                : "Administrative password reset";
        auditService.recordEvent(
                target,
                "ADMIN_PASSWORD_RESET",
                "Password reset by actorUserId=" + actorUserId + ". Reason: " + reason,
                "USER",
                target.getUserId().toString()
        );
    }
}
