package com.goldenlife.backend.modules.membership.dto.request;

import com.goldenlife.backend.modules.membership.enums.MembershipType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MembershipPlanRequest(
        @NotBlank(message = "Plan code is required")
        @Size(max = 50, message = "Plan code cannot exceed 50 characters")
        String planCode,

        @NotBlank(message = "Plan name is required")
        @Size(max = 150, message = "Plan name cannot exceed 150 characters")
        String planName,

        String planDescription,

        @NotNull(message = "Membership fee is required")
        @DecimalMin(value = "0.00", message = "Membership fee cannot be negative")
        BigDecimal membershipFee,

        @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
        String currencyCode,

        @Positive(message = "Validity days must be positive when specified")
        Integer validityDays,

        @NotNull(message = "Membership type is required")
        MembershipType membershipType,

        Boolean renewable,

        Boolean active,

        Short displayOrder
) {
}
