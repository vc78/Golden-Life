package com.goldenlife.backend.modules.support.dto.response;

import com.goldenlife.backend.modules.support.enums.EscalationStatus;
import java.time.LocalDateTime;

public record SupportEscalationResponse(Long escalationId, Long escalatedToUserId, Short level, String reason,
        EscalationStatus status, LocalDateTime escalatedAt, LocalDateTime resolvedAt) {
}
