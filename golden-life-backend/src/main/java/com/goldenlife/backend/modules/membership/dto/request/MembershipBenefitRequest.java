package com.goldenlife.backend.modules.membership.dto.request;

import com.goldenlife.backend.modules.membership.enums.BenefitCategory;
import com.goldenlife.backend.modules.membership.enums.BenefitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MembershipBenefitRequest(
        @NotBlank(message = "Benefit code is required")
        @Size(max = 50, message = "Benefit code cannot exceed 50 characters")
        String benefitCode,

        @NotBlank(message = "Benefit name is required")
        @Size(max = 150, message = "Benefit name cannot exceed 150 characters")
        String benefitName,

        @NotNull(message = "Benefit category is required")
        BenefitCategory benefitCategory,

        String benefitDescription,

        @NotNull(message = "Benefit type is required")
        BenefitType benefitType,

        @DecimalMin(value = "0.00", message = "Benefit value cannot be negative")
        BigDecimal benefitValue,

        @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
        String currencyCode,

        String termsAndConditions,

        Boolean active
) {
}
