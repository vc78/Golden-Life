package com.goldenlife.backend.modules.membership.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InitiateMembershipPaymentRequest(
        @Positive(message = "Payment method ID must be positive")
        Long paymentMethodId,

        @Size(max = 100, message = "Provider code cannot exceed 100 characters")
        String providerCode,

        @Size(max = 150, message = "Idempotency key cannot exceed 150 characters")
        String idempotencyKey
) {
}
