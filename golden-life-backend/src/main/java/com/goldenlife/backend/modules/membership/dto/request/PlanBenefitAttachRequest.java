package com.goldenlife.backend.modules.membership.dto.request;

import com.goldenlife.backend.modules.membership.enums.BenefitLimitPeriod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PlanBenefitAttachRequest(
        @NotNull(message = "Benefit ID is required")
        @Positive(message = "Benefit ID must be positive")
        Long benefitId,

        @Positive(message = "Benefit limit must be positive when specified")
        Integer benefitLimit,

        BenefitLimitPeriod benefitLimitPeriod,

        Boolean mandatory,

        Boolean active,

        String eligibilityConditions
) {
}
