package com.goldenlife.backend.integration.event.definition;

import java.time.Instant;

public record InventoryReservedEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long reservationId, Long orderId) implements IntegrationEvent {
}
