package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.BenefitUsageStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BenefitUsageResponse(
        Long benefitUsageId,
        Long membershipId,
        Long membershipBenefitId,
        String benefitCode,
        String benefitName,
        String usageReference,
        BenefitUsageStatus usageStatus,
        String serviceDescription,
        BigDecimal benefitValue,
        String currencyCode,
        LocalDateTime requestedAt,
        LocalDateTime completedAt
) {
}
