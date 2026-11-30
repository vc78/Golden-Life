package com.goldenlife.backend.modules.security.dto.response;

import java.time.LocalDateTime;

public record AuthorizationDecisionResponse(
        boolean allowed,
        Long userId,
        String requiredAuthority,
        String resourceType,
        String resourceId,
        String reason,
        LocalDateTime evaluatedAt
) {
    public static AuthorizationDecisionResponse allow(
            Long userId,
            String requiredAuthority,
            String resourceType,
            String resourceId,
            String reason
    ) {
        return new AuthorizationDecisionResponse(true, userId, requiredAuthority, resourceType, resourceId, reason, LocalDateTime.now());
    }

    public static AuthorizationDecisionResponse deny(
            Long userId,
            String requiredAuthority,
            String resourceType,
            String resourceId,
            String reason
    ) {
        return new AuthorizationDecisionResponse(false, userId, requiredAuthority, resourceType, resourceId, reason, LocalDateTime.now());
    }
}
