package com.goldenlife.backend.modules.security.dto.response;

import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import java.time.LocalDateTime;

public record SecurityAuditResponse(
        Long securityAuditLogId,
        String auditReference,
        Long userId,
        SecurityActionType actionType,
        String resourceType,
        Long resourceId,
        String actionDescription,
        SecurityActionStatus actionStatus,
        LocalDateTime occurredAt
) {
}
