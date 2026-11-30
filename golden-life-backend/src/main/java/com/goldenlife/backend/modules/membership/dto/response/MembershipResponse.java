package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.enums.MembershipType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MembershipResponse(
        Long membershipId,
        String membershipNumber,
        Long userId,
        Long planId,
        String planCode,
        String planName,
        MembershipType membershipType,
        BigDecimal membershipFee,
        String currencyCode,
        Long applicationId,
        MembershipStatus membershipStatus,
        LocalDate membershipStartDate,
        LocalDate membershipEndDate,
        LocalDateTime activationDate,
        LocalDateTime expirationDate,
        boolean autoRenew,
        LocalDateTime createdAt
) {
}
