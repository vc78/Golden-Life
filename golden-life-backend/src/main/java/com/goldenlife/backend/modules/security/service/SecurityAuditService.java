package com.goldenlife.backend.modules.security.service;

import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityAuditResponse;
import org.springframework.data.domain.Pageable;

public interface SecurityAuditService {

    void recordEvent(
            Long actorUserId,
            SecurityActionType actionType,
            String resourceType,
            Long resourceId,
            String description,
            SecurityActionStatus status
    );

    void recordAccessDenied(
            Long userId,
            String resourceType,
            Long resourceId,
            String reason
    );

    PagedSecurityResponse<SecurityAuditResponse> getAuditLogs(
            Long userId,
            SecurityActionType actionType,
            SecurityActionStatus actionStatus,
            Pageable pageable
    );
}
