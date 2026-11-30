package com.goldenlife.backend.modules.security.evaluator;

import com.goldenlife.backend.modules.security.dto.response.AuthorizationDecisionResponse;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * Spring Security PermissionEvaluator delegating to database-backed AuthorizationEvaluationService.
 * Ready to be attached to DefaultMethodSecurityExpressionHandler when @EnableMethodSecurity is enabled.
 */
@Component
public class GoldenLifePermissionEvaluator implements PermissionEvaluator {

    private final AuthorizationEvaluationService evaluationService;

    public GoldenLifePermissionEvaluator(AuthorizationEvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || permission == null) {
            return false;
        }
        if (targetDomainObject instanceof ResourceDomain domain) {
            return evaluationService.evaluateResourceAccess(authentication, domain, null, permission.toString()).allowed();
        }
        return evaluationService.hasPermission(authentication, permission.toString());
    }

    @Override
    public boolean hasPermission(
            Authentication authentication,
            Serializable targetId,
            String targetType,
            Object permission
    ) {
        if (authentication == null || targetType == null || permission == null) {
            return false;
        }
        ResourceDomain domain;
        try {
            domain = ResourceDomain.valueOf(targetType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return false;
        }
        Long resourceId = null;
        if (targetId instanceof Long idLong) {
            resourceId = idLong;
        } else if (targetId != null) {
            try {
                resourceId = Long.parseLong(targetId.toString());
            } catch (NumberFormatException ex) {
                return false;
            }
        }
        AuthorizationDecisionResponse decision = evaluationService.evaluateResourceAccess(
                authentication,
                domain,
                resourceId,
                permission.toString()
        );
        return decision.allowed();
    }
}
