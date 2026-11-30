package com.goldenlife.backend.modules.membership.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MembershipKitItemRequest(
        @NotNull(message = "Product variant ID is required")
        @Positive(message = "Variant ID must be positive")
        Long variantId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
        BigDecimal quantity
) {
}
