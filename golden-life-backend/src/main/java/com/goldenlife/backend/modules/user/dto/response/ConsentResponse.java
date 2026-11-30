package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.enums.ConsentType;
import java.time.LocalDateTime;

public record ConsentResponse(
        Long consentId,
        Long userId,
        ConsentType consentType,
        String consentVersion,
        boolean accepted,
        LocalDateTime consentedAt,
        LocalDateTime withdrawnAt,
        LocalDateTime createdAt
) {
}
