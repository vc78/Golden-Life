package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import org.springframework.security.core.Authentication;

import java.util.Collection;

public interface AuthorizationEvaluationService {

    boolean hasRole(Authentication authentication, String roleName);

    boolean hasAnyRole(Authentication authentication, String... roleNames);

    boolean hasPermission(Authentication authentication, String permissionName);

    boolean hasAllPermissions(Authentication authentication, Collection<String> permissionNames);

    AuthorizationDecisionResponse evaluateResourceAccess(
            Authentication authentication,
            ResourceDomain domain,
            Long resourceId,
            String requiredPermission
    );

    void requireRole(Authentication authentication, String... allowedRoles);

    void requirePermission(Authentication authentication, String requiredPermission);

    void requireAdminAuditAccess(Authentication authentication);

    void requirePolicyManagementAccess(Authentication authentication);

    void requireSecurityReadAccess(Authentication authentication);
}
