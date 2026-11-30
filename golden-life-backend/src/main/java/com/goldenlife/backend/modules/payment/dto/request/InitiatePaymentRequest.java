package com.goldenlife.backend.modules.payment.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InitiatePaymentRequest(
        @NotNull(message = "Order ID is required")
        @Positive(message = "Order ID must be positive")
        Long orderId,

        @Positive(message = "Payment method ID must be positive")
        Long paymentMethodId,

        @Size(max = 100, message = "Provider code cannot exceed 100 characters")
        String providerCode,

        @Size(max = 150, message = "Idempotency key cannot exceed 150 characters")
        String idempotencyKey
) {
}
