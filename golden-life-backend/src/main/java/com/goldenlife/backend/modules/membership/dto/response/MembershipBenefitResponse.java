package com.goldenlife.backend.modules.membership.dto.response;

import com.goldenlife.backend.modules.membership.enums.BenefitCategory;
import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import com.goldenlife.backend.modules.membership.enums.BenefitType;

import java.math.BigDecimal;

public record MembershipBenefitResponse(
        Long planBenefitId,
        Long membershipBenefitId,
        String benefitCode,
        String benefitName,
        BenefitCategory benefitCategory,
        String benefitDescription,
        BenefitType benefitType,
        BigDecimal benefitValue,
        String currencyCode,
        Integer benefitLimit,
        BenefitLimitPeriod benefitLimitPeriod,
        boolean mandatory,
        boolean active,
        String termsAndConditions
) {
}
