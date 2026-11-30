package com.goldenlife.backend.integration.event.definition;

import java.time.Instant;

public record InventoryReleasedEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long reservationId, Long orderId, String reason) implements IntegrationEvent {
}
