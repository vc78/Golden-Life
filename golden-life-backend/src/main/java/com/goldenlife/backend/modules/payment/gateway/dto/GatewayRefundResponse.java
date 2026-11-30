package com.goldenlife.backend.modules.payment.gateway.dto;

public record GatewayRefundResponse(
        boolean accepted,
        String gatewayRefundId,
        String providerStatus,
        Short httpStatusCode,
        String sanitizedRequestPayload,
        String sanitizedResponsePayload,
        String errorCode,
        String errorMessage
) {
}
