package com.goldenlife.backend.integration.event.definition;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentSucceededEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long orderId, Long paymentId, BigDecimal amount, String currency) implements IntegrationEvent {
    public PaymentSucceededEvent {
        if (orderId == null || orderId <= 0)
            throw new IllegalArgumentException("orderId is invalid");
        if (paymentId == null || paymentId <= 0)
            throw new IllegalArgumentException("paymentId is invalid");
        if (amount == null || amount.signum() < 0)
            throw new IllegalArgumentException("amount is invalid");
    }
}
