package com.goldenlife.backend.modules.analytics.kpi;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.exception.AnalyticsAuthorizationException;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Enforces internal BI role/permission access and prevents customer/external access to business analytics.
 */
@Component
public class AnalyticsSecurityService {

    private final AuthorizationEvaluationService authz;
    private final SecurityContextUserResolver userResolver;

    public AnalyticsSecurityService(
            AuthorizationEvaluationService authz,
            SecurityContextUserResolver userResolver
    ) {
        this.authz = authz;
        this.userResolver = userResolver;
    }

    public User requireBusinessAnalyticsRead(Authentication authentication) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        boolean allowed = authz.hasPermission(authentication, AnalyticsConstants.PERMISSION_REPORT_VIEW)
                || authz.hasAnyRole(
                        authentication,
                        AnalyticsConstants.ROLE_SUPER_ADMIN,
                        AnalyticsConstants.ROLE_FINANCE_ADMIN,
                        AnalyticsConstants.ROLE_AUDITOR,
                        AnalyticsConstants.ROLE_ORDER_MANAGER,
                        AnalyticsConstants.ROLE_INVENTORY_MANAGER,
                        AnalyticsConstants.ROLE_PROCUREMENT_MANAGER,
                        AnalyticsConstants.ROLE_DELIVERY_MANAGER,
                        AnalyticsConstants.ROLE_MARKETING_MANAGER,
                        AnalyticsConstants.ROLE_SERVICE_COORDINATOR
                );
        if (!allowed) {
            throw new AnalyticsAuthorizationException(
                    "Access denied: business analytics requires internal analytics or management authorization"
            );
        }
        return user;
    }

    public User requireFinanceAnalyticsRead(Authentication authentication) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        boolean allowed = authz.hasPermission(authentication, AnalyticsConstants.PERMISSION_FINANCE_VIEW)
                || authz.hasPermission(authentication, AnalyticsConstants.PERMISSION_FINANCE_MANAGE)
                || authz.hasAnyRole(
                        authentication,
                        AnalyticsConstants.ROLE_SUPER_ADMIN,
                        AnalyticsConstants.ROLE_FINANCE_ADMIN,
                        AnalyticsConstants.ROLE_AUDITOR
                );
        if (!allowed) {
            throw new AnalyticsAuthorizationException(
                    "Access denied: finance analytics requires FINANCE_VIEW, FINANCE_MANAGE, or Finance/Auditor role"
            );
        }
        return user;
    }

    public User requireAnalyticsExecution(Authentication authentication) {
        User user = userResolver.requireActiveAuthenticatedUser(authentication);
        boolean allowed = authz.hasPermission(authentication, AnalyticsConstants.PERMISSION_REPORT_EXPORT)
                || authz.hasAnyRole(
                        authentication,
                        AnalyticsConstants.ROLE_SUPER_ADMIN,
                        AnalyticsConstants.ROLE_FINANCE_ADMIN,
                        AnalyticsConstants.ROLE_AUDITOR
                );
        if (!allowed) {
            throw new AnalyticsAuthorizationException(
                    "Access denied: KPI calculation and report execution require REPORT_EXPORT or Admin/Auditor role"
            );
        }
        return user;
    }
}
