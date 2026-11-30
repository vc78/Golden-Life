package com.goldenlife.backend.modules.user.dto.response;

import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentStatus;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import java.time.LocalDateTime;

public record ConsentHistoryResponse(
        Long consentRecordId,
        String consentReference,
        Long userId,
        ConsentType consentType,
        ConsentStatus consentStatus,
        ConsentSource consentSource,
        String policyVersion,
        String consentDescription,
        LocalDateTime consentedAt,
        LocalDateTime withdrawnAt,
        LocalDateTime createdAt
) {
}
