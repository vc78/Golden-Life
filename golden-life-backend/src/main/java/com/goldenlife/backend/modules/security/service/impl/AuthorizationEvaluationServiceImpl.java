package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.security.constants.SecurityConstants;
import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.enums.PolicyCategory;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.security.exception.AuthorizationEvaluationException;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.ResourceOwnershipService;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.security.service.SecurityPolicyService;
import com.goldenlife.backend.modules.security.service.UserAuthorizationService;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;

@Service("authz")
@Transactional(readOnly = true)
public class AuthorizationEvaluationServiceImpl implements AuthorizationEvaluationService {

    private final SecurityContextUserResolver userResolver;
    private final UserAuthorizationService userAuthorizationService;
    private final ResourceOwnershipService ownershipService;
    private final SecurityPolicyService policyService;
    private final SecurityAuditService auditService;

    public AuthorizationEvaluationServiceImpl(
            SecurityContextUserResolver userResolver,
            UserAuthorizationService userAuthorizationService,
            ResourceOwnershipService ownershipService,
            SecurityPolicyService policyService,
            SecurityAuditService auditService
    ) {
        this.userResolver = userResolver;
        this.userAuthorizationService = userAuthorizationService;
        this.ownershipService = ownershipService;
        this.policyService = policyService;
        this.auditService = auditService;
    }

    @Override
    public boolean hasRole(Authentication authentication, String roleName) {
        return hasAnyRole(authentication, roleName);
    }

    @Override
    public boolean hasAnyRole(Authentication authentication, String... roleNames) {
        if (roleNames == null || roleNames.length == 0) {
            return false;
        }
        try {
            User user = userResolver.requireActiveAuthenticatedUser(authentication);
            for (String roleName : roleNames) {
                if (userAuthorizationService.hasRole(user.getUserId(), roleName)) {
                    return true;
                }
            }
            return hasAuthorityOnPrincipal(authentication, roleNames, true);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean hasPermission(Authentication authentication, String permissionName) {
        if (permissionName == null || permissionName.isBlank()) {
            return false;
        }
        try {
            User user = userResolver.requireActiveAuthenticatedUser(authentication);
            AuthorizationDecisionResponse policyDecision = policyService.evaluatePolicies(user.getUserId(), PolicyCategory.AUTHORIZATION);
            if (!policyDecision.allowed()) {
                return false;
            }
            if (userAuthorizationService.hasPermission(user.getUserId(), permissionName)) {
                return true;
            }
            return hasAuthorityOnPrincipal(authentication, new String[]{permissionName}, false);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public boolean hasAllPermissions(Authentication authentication, Collection<String> permissionNames) {
        if (permissionNames == null || permissionNames.isEmpty()) {
            return false;
        }
        for (String p : permissionNames) {
            if (!hasPermission(authentication, p)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public AuthorizationDecisionResponse evaluateResourceAccess(
            Authentication authentication,
            ResourceDomain domain,
            Long resourceId,
            String requiredPermission
    ) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        AuthorizationDecisionResponse policyDecision = policyService.evaluatePolicies(user.getUserId(), PolicyCategory.ACCESS_CONTROL);
        if (!policyDecision.allowed()) {
            return policyDecision;
        }

        if (resourceId != null && ownershipService.isResourceOwner(user.getUserId(), domain, resourceId)) {
            if (requiredPermission == null || requiredPermission.isBlank()
                    || userAuthorizationService.hasPermission(user.getUserId(), requiredPermission)) {
                return AuthorizationDecisionResponse.allow(
                        user.getUserId(),
                        requiredPermission,
                        domain.name(),
                        resourceId.toString(),
                        "Authorized as verified resource owner"
                );
            }
        }

        if (userAuthorizationService.hasRole(user.getUserId(), SecurityConstants.ROLE_SUPER_ADMIN)
                || (requiredPermission != null && userAuthorizationService.hasPermission(user.getUserId(), requiredPermission))) {
            if (resourceId == null || !isCustomerOnlyResourceDomain(domain)
                    || userAuthorizationService.hasRole(user.getUserId(), SecurityConstants.ROLE_SUPER_ADMIN)) {
                return AuthorizationDecisionResponse.allow(
                        user.getUserId(),
                        requiredPermission,
                        domain != null ? domain.name() : null,
                        resourceId != null ? resourceId.toString() : null,
                        "Authorized by role/permission"
                );
            }
        }

        return AuthorizationDecisionResponse.deny(
                user.getUserId(),
                requiredPermission,
                domain != null ? domain.name() : null,
                resourceId != null ? resourceId.toString() : null,
                "Insufficient permissions or ownership"
        );
    }

    @Override
    public void requireRole(Authentication authentication, String... allowedRoles) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        if (!hasAnyRole(authentication, allowedRoles)) {
            auditService.recordAccessDenied(
                    user.getUserId(),
                    "ROLE_CHECK",
                    null,
                    "Required one of roles: " + Arrays.toString(allowedRoles)
            );
            throw new AuthorizationEvaluationException("Access denied: insufficient role privileges");
        }
    }

    @Override
    public void requirePermission(Authentication authentication, String requiredPermission) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        if (!hasPermission(authentication, requiredPermission)) {
            auditService.recordAccessDenied(
                    user.getUserId(),
                    "PERMISSION_CHECK",
                    null,
                    "Required permission: " + requiredPermission
            );
            throw new AuthorizationEvaluationException("Access denied: missing permission " + requiredPermission);
        }
    }

    @Override
    public void requireAdminAuditAccess(Authentication authentication) {
        requireRole(authentication, SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_AUDITOR);
    }

    @Override
    public void requirePolicyManagementAccess(Authentication authentication) {
        requireRole(authentication, SecurityConstants.ROLE_SUPER_ADMIN);
    }

    @Override
    public void requireSecurityReadAccess(Authentication authentication) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        if (hasAnyRole(authentication, SecurityConstants.ROLE_SUPER_ADMIN, SecurityConstants.ROLE_AUDITOR)
                || hasPermission(authentication, SecurityConstants.PERMISSION_USER_VIEW)) {
            return;
        }
        auditService.recordAccessDenied(user.getUserId(), "SECURITY_MODULE", null, "Security administration read denied");
        throw new AuthorizationEvaluationException("Access denied: administrative security read privileges required");
    }

    private boolean hasAuthorityOnPrincipal(Authentication auth, String[] candidates, boolean rolePrefix) {
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        for (GrantedAuthority ga : auth.getAuthorities()) {
            String authority = ga.getAuthority();
            for (String candidate : candidates) {
                if (candidate == null) {
                    continue;
                }
                String upper = candidate.trim().toUpperCase();
                if (rolePrefix) {
                    String prefixed = upper.startsWith("ROLE_") ? upper : "ROLE_" + upper;
                    if (prefixed.equals(authority) || upper.equals(authority)) {
                        return true;
                    }
                } else if (upper.equals(authority)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isCustomerOnlyResourceDomain(ResourceDomain domain) {
        return domain == ResourceDomain.CUSTOMER_ADDRESS || domain == ResourceDomain.CUSTOMER_PROFILE;
    }
}
