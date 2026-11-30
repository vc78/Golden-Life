package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.AdminUserStatusUpdateRequest;
import com.goldenlife.backend.modules.user.dto.response.UserStatusResponse;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.InvalidUserStatusException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.UserMapper;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAccountService;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountServiceImpl implements UserAccountService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserValidationService validationService;
    private final UserAuditService auditService;
    private final UserRoleRepository userRoleRepository;

    public UserAccountServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            UserValidationService validationService,
            UserAuditService auditService
    ) {
        this(userRepository, userMapper, validationService, auditService, null);
    }

    @Autowired
    public UserAccountServiceImpl(
            UserRepository userRepository,
            UserMapper userMapper,
            UserValidationService validationService,
            UserAuditService auditService,
            UserRoleRepository userRoleRepository
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.validationService = validationService;
        this.auditService = auditService;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatusResponse getAccountStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        return userMapper.toUserStatusResponse(user);
    }

    @Override
    @Transactional
    public UserStatusResponse activateAfterVerification(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        validationService.validateUserNotBlocked(user);

        if (user.getAccountStatus() == UserStatus.ACTIVE) {
            return userMapper.toUserStatusResponse(user);
        }
        if (user.getAccountStatus() != UserStatus.PENDING_VERIFICATION) {
            throw new InvalidUserStatusException(
                    "Only accounts in PENDING_VERIFICATION status can be activated by verification"
            );
        }
        if (!user.isMobileVerified() && !user.isEmailVerified()) {
            throw new InvalidUserStatusException(
                    "Account cannot be activated before mobile or email verification is completed"
            );
        }

        UserStatus previous = user.getAccountStatus();
        user.setAccountStatus(UserStatus.ACTIVE);
        User saved = userRepository.save(user);

        auditService.recordAccountStatusChange(saved, saved, previous, UserStatus.ACTIVE, "Verification completed");
        return userMapper.toUserStatusResponse(saved);
    }

    @Override
    @Transactional
    public UserStatusResponse deactivateCustomerAccount(Long userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        validationService.validateUserNotBlocked(user);
        if (user.getAccountStatus() == UserStatus.INACTIVE) {
            throw new InvalidUserStatusException("Account is already inactive");
        }

        UserStatus previous = user.getAccountStatus();
        user.setAccountStatus(UserStatus.INACTIVE);
        User saved = userRepository.save(user);

        auditService.recordEvent(
                saved,
                UserConstants.ACTIVITY_ACCOUNT_DEACTIVATED,
                "Customer deactivated account from " + previous + ". Reason: " + (reason != null ? reason : "Self request"),
                "USER",
                saved.getUserId().toString()
        );
        return userMapper.toUserStatusResponse(saved);
    }

    @Override
    @Transactional
    public UserStatusResponse updateAccountStatusByAdmin(
            Long actorUserId,
            Long targetUserId,
            AdminUserStatusUpdateRequest request
    ) {
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + targetUserId));
        User actorUser = actorUserId != null
                ? userRepository.findById(actorUserId).orElse(null)
                : null;

        UserStatus previousStatus = targetUser.getAccountStatus();
        validationService.validateAccountStatusTransition(previousStatus, request.targetStatus());

        if ((request.targetStatus() == UserStatus.INACTIVE || request.targetStatus() == UserStatus.BLOCKED)
                && previousStatus == UserStatus.ACTIVE
                && userRoleRepository != null) {
            boolean isSuperAdmin = userRoleRepository.findActiveRolesByUserId(targetUserId).stream()
                    .anyMatch(ur -> "SUPER_ADMIN".equals(ur.getRole().getRoleName()));
            if (isSuperAdmin && userRoleRepository.countActiveUsersWithRole("SUPER_ADMIN") <= 1) {
                throw new BusinessRuleException("Cannot deactivate or block the last active SUPER_ADMIN");
            }
        }

        targetUser.setAccountStatus(request.targetStatus());
        User saved = userRepository.save(targetUser);

        auditService.recordAccountStatusChange(
                saved,
                actorUser,
                previousStatus,
                request.targetStatus(),
                request.reason().trim()
        );
        return userMapper.toUserStatusResponse(saved);
    }
}
