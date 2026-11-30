package com.goldenlife.backend.modules.membership.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BenefitUsageRequest(
        @NotNull(message = "Benefit ID is required")
        @Positive(message = "Benefit ID must be positive")
        Long benefitId,

        @Size(max = 2000, message = "Service description cannot exceed 2000 characters")
        String serviceDescription,

        @DecimalMin(value = "0.00", message = "Benefit value cannot be negative")
        BigDecimal benefitValue,

        @Size(max = 2000, message = "Service notes cannot exceed 2000 characters")
        String serviceNotes
) {
}
