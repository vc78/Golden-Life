package com.goldenlife.backend.modules.order.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ReturnItemQuantityRequest(
        @NotNull(message = "Order item ID is required")
        @Positive(message = "Order item ID must be positive")
        Long orderItemId,

        @NotNull(message = "Return quantity is required")
        @DecimalMin(value = "0.001", message = "Return quantity must be greater than zero")
        BigDecimal quantity
) {
}
