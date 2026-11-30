package com.goldenlife.backend.modules.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record VerifyCheckoutCallbackRequest(
        @NotNull(message = "Payment ID is required")
        @Positive(message = "Payment ID must be positive")
        Long paymentId,

        @NotBlank(message = "Provider order ID is required")
        String providerOrderId,

        @NotBlank(message = "Provider payment ID is required")
        String providerPaymentId,

        @NotBlank(message = "Provider signature is required")
        String providerSignature
) {
}
