package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.MembershipType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MembershipPlanResponse(
        Long membershipPlanId,
        String planCode,
        String planName,
        String planDescription,
        BigDecimal membershipFee,
        String currencyCode,
        Integer validityDays,
        MembershipType membershipType,
        boolean renewable,
        boolean active,
        short displayOrder,
        List<MembershipBenefitResponse> benefits,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
