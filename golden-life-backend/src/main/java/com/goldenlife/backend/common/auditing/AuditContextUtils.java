package com.goldenlife.backend.common.auditing;

import com.goldenlife.backend.common.constants.CommonConstants;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Resolves the current actor name for auditing purposes without creating circular dependencies
 * with business modules.
 */
public final class AuditContextUtils {

    private AuditContextUtils() {
    }

    public static String resolveCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return CommonConstants.SYSTEM_AUDITOR;
        }
        String name = authentication.getName();
        return (name == null || name.isBlank()) ? CommonConstants.SYSTEM_AUDITOR : name.trim();
    }
}
