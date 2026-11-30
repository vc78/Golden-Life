package com.goldenlife.backend.integration.event.definition;

import java.time.Instant;

public record PaymentFailedEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long orderId, Long paymentId, String failureCode) implements IntegrationEvent {
    public PaymentFailedEvent {
        if (orderId == null || orderId <= 0)
            throw new IllegalArgumentException("orderId is invalid");
        if (paymentId == null || paymentId <= 0)
            throw new IllegalArgumentException("paymentId is invalid");
        if (failureCode == null || failureCode.isBlank())
            throw new IllegalArgumentException("failureCode is required");
    }
}
