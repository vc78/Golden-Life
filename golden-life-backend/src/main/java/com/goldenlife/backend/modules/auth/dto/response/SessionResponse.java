package com.goldenlife.backend.modules.auth.dto.response;

import java.time.LocalDateTime;

public record SessionResponse(
        Long sessionId,
        String deviceName,
        String ipAddress,
        String userAgent,
        LocalDateTime createdAt,
        LocalDateTime lastActivityAt,
        LocalDateTime expiresAt,
        boolean currentSession
) {
}
