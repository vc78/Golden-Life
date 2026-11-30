package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.security.constants.SecurityConstants;
import com.goldenlife.backend.modules.security.dto.request.RoleAssignmentRequest;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;
import com.goldenlife.backend.modules.security.exception.RoleNotFoundException;
import com.goldenlife.backend.modules.security.exception.SecurityPolicyViolationException;
import com.goldenlife.backend.modules.security.exception.UnauthorizedRoleAssignmentException;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.service.RoleAssignmentService;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleAssignmentServiceImpl implements RoleAssignmentService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final SecurityContextUserResolver userResolver;
    private final UserAuthorizationService userAuthorizationService;
    private final SecurityAuditService auditService;
    private final SecurityMapper securityMapper;

    public RoleAssignmentServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            SecurityContextUserResolver userResolver,
            UserAuthorizationService userAuthorizationService,
            SecurityAuditService auditService,
            SecurityMapper securityMapper
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userResolver = userResolver;
        this.userAuthorizationService = userAuthorizationService;
        this.auditService = auditService;
        this.securityMapper = securityMapper;
    }

    @Override
    @Transactional
    public UserRoleResponse assignRoleToUser(
            Authentication actorAuth,
            Long targetUserId,
            Long roleId,
            RoleAssignmentRequest request
    ) {
        User actor = requireSuperAdminActor(actorAuth, "assign roleId=" + roleId + " to userId=" + targetUserId);

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + targetUserId));
        if (targetUser.getAccountStatus() == UserStatus.BLOCKED) {
            throw new SecurityPolicyViolationException("Cannot assign roles to a blocked user account");
        }

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + roleId));
        if (!role.isActive()) {
            throw new SecurityPolicyViolationException("Cannot assign an inactive role: " + role.getRoleName());
        }

        if (userRoleRepository.existsByUser_UserIdAndRole_RoleId(targetUserId, roleId)) {
            throw new BusinessRuleException("User already holds role: " + role.getRoleName());
        }

        UserRole userRole = new UserRole(targetUser, role);
        userRole.setAssignedBy(actor);
        userRoleRepository.save(userRole);

        userAuthorizationService.invalidateUserAuthorizationCache(targetUserId);

        String reason = request != null && request.reason() != null ? request.reason().trim() : "Administrative assignment";
        auditService.recordEvent(
                actor.getUserId(),
                SecurityActionType.ROLE_CHANGED,
                "USER_ROLE",
                targetUserId,
                "Assigned role " + role.getRoleName() + " to userId=" + targetUserId + ". Reason: " + reason,
                SecurityActionStatus.SUCCESS
        );

        return buildUserRoleResponse(targetUserId);
    }

    @Override
    @Transactional
    public UserRoleResponse removeRoleFromUser(
            Authentication actorAuth,
            Long targetUserId,
            Long roleId,
            String reason
    ) {
        User actor = requireSuperAdminActor(actorAuth, "remove roleId=" + roleId + " from userId=" + targetUserId);

        if (!userRepository.existsById(targetUserId)) {
            throw new UserNotFoundException("User not found with id: " + targetUserId);
        }

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + roleId));

        if (actor.getUserId().equals(targetUserId) && SecurityConstants.ROLE_SUPER_ADMIN.equals(role.getRoleName())) {
            throw new UnauthorizedRoleAssignmentException("Administrators cannot remove their own SUPER_ADMIN role");
        }

        List<UserRole> currentRoles = userRoleRepository.findByUser_UserId(targetUserId);
        UserRole toRemove = currentRoles.stream()
                .filter(ur -> ur.getRole().getRoleId().equals(roleId))
                .findFirst()
                .orElseThrow(() -> new RoleNotFoundException("User does not hold role: " + role.getRoleName()));

        userRoleRepository.delete(toRemove);
        userAuthorizationService.invalidateUserAuthorizationCache(targetUserId);

        auditService.recordEvent(
                actor.getUserId(),
                SecurityActionType.ROLE_CHANGED,
                "USER_ROLE",
                targetUserId,
                "Removed role " + role.getRoleName() + " from userId=" + targetUserId
                        + (reason != null && !reason.isBlank() ? ". Reason: " + reason.trim() : ""),
                SecurityActionStatus.SUCCESS
        );

        return buildUserRoleResponse(targetUserId);
    }

    private User requireSuperAdminActor(Authentication actorAuth, String attemptedAction) {
        User actor = userResolver.requireActiveAuthenticatedUser(actorAuth);
        boolean isSuperAdminInDb = userAuthorizationService.hasRole(actor.getUserId(), SecurityConstants.ROLE_SUPER_ADMIN);
        boolean isSuperAdminInAuth = actorAuth.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + SecurityConstants.ROLE_SUPER_ADMIN).equals(a.getAuthority())
                        || SecurityConstants.ROLE_SUPER_ADMIN.equals(a.getAuthority()));

        if (!isSuperAdminInDb && !isSuperAdminInAuth) {
            auditService.recordAccessDenied(
                    actor.getUserId(),
                    "USER_ROLE",
                    null,
                    "Unauthorized privilege escalation attempt to " + attemptedAction
            );
            throw new UnauthorizedRoleAssignmentException("Only SUPER_ADMIN may assign or remove user roles");
        }
        return actor;
    }

    private UserRoleResponse buildUserRoleResponse(Long userId) {
        List<UserRoleResponse.AssignedRoleDetail> roles = userRoleRepository.findActiveRolesByUserId(userId).stream()
                .map(securityMapper::toAssignedRoleDetail)
                .toList();
        return new UserRoleResponse(userId, roles);
    }
}
