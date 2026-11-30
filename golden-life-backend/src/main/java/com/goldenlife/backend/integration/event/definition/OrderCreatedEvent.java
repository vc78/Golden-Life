package com.goldenlife.backend.integration.event.definition;

import java.time.Instant;

public record OrderCreatedEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long customerId, String orderNumber, String currency) implements IntegrationEvent {
    public OrderCreatedEvent {
        if (eventId == null || eventId.isBlank())
            throw new IllegalArgumentException("eventId is required");
        if (aggregateId == null || aggregateId.isBlank())
            throw new IllegalArgumentException("aggregateId is required");
        if (customerId == null || customerId <= 0)
            throw new IllegalArgumentException("customerId is invalid");
    }

    public OrderCreatedEvent(Long orderId, Long customerId, String orderNumber, String currency,
            String idempotencyKey) {
        this(java.util.UUID.randomUUID().toString(), "ORDER_CREATED", "order", "ORDER", String.valueOf(orderId),
                Instant.now(), "1", idempotencyKey, customerId, orderNumber, currency);
    }
}
