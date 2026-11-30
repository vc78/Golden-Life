package com.goldenlife.backend.modules.payment.gateway.dto;

import java.math.BigDecimal;

public record ParsedWebhookEvent(
        String providerCode,
        String providerEventId,
        String eventType,
        String providerOrderId,
        String providerPaymentId,
        String providerRefundId,
        BigDecimal amount,
        String currencyCode,
        String failureCode,
        String failureReason,
        long eventEpochSeconds
) {
}
