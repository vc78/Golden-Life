package com.goldenlife.backend.modules.security.mapper;

import com.goldenlife.backend.modules.auth.entity.SecurityAuditLog;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.PermissionResponse;
import com.goldenlife.backend.modules.security.dto.response.RoleResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityAuditResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityPolicyResponse;
import com.goldenlife.backend.modules.security.dto.response.UserRoleResponse;
import com.goldenlife.backend.modules.security.entity.SecurityPolicy;
import com.goldenlife.backend.modules.user.entity.Permission;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class SecurityMapper {

    public RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(
                role.getRoleId(),
                role.getRoleName(),
                role.getRoleDescription(),
                role.isActive(),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    public PermissionResponse toPermissionResponse(Permission permission) {
        return new PermissionResponse(
                permission.getPermissionId(),
                permission.getPermissionName(),
                permission.getModuleName(),
                permission.getPermissionDescription(),
                permission.getCreatedAt()
        );
    }

    public UserRoleResponse.AssignedRoleDetail toAssignedRoleDetail(UserRole userRole) {
        Role role = userRole.getRole();
        return new UserRoleResponse.AssignedRoleDetail(
                userRole.getUserRoleId(),
                role.getRoleId(),
                role.getRoleName(),
                role.getRoleDescription(),
                role.isActive(),
                userRole.getAssignedAt(),
                userRole.getAssignedBy() != null ? userRole.getAssignedBy().getUserId() : null
        );
    }

    public SecurityPolicyResponse toPolicyResponse(SecurityPolicy policy) {
        return new SecurityPolicyResponse(
                policy.getSecurityPolicyId(),
                policy.getPolicyCode(),
                policy.getPolicyName(),
                policy.getPolicyCategory(),
                policy.getPolicyDescription(),
                policy.getEnforcementLevel(),
                policy.getPolicyVersion(),
                policy.getEffectiveFrom(),
                policy.getEffectiveUntil(),
                policy.getPolicyStatus(),
                policy.getApprovedBy() != null ? policy.getApprovedBy().getUserId() : null,
                policy.getApprovedAt(),
                policy.getCreatedAt(),
                policy.getUpdatedAt()
        );
    }

    public SecurityAuditResponse toAuditResponse(SecurityAuditLog log) {
        return new SecurityAuditResponse(
                log.getSecurityAuditLogId(),
                log.getAuditReference(),
                log.getUser() != null ? log.getUser().getUserId() : null,
                log.getActionType(),
                log.getResourceType(),
                log.getResourceId(),
                log.getActionDescription(),
                log.getActionStatus(),
                log.getOccurredAt()
        );
    }

    public <T> PagedSecurityResponse<T> toPagedResponse(Page<T> page) {
        return new PagedSecurityResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
