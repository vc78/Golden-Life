package com.goldenlife.backend.modules.payment.gateway.dto;

public record GatewayPaymentResponse(
        boolean accepted,
        String providerCode,
        String providerOrderId,
        String checkoutKeyId,
        Short httpStatusCode,
        String sanitizedRequestPayload,
        String sanitizedResponsePayload,
        String failureCode,
        String failureMessage
) {
}
