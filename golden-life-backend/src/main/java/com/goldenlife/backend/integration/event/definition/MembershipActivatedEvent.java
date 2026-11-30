package com.goldenlife.backend.integration.event.definition;

import java.time.Instant;

public record MembershipActivatedEvent(String eventId, String eventType, String sourceModule,
        String aggregateType, String aggregateId, Instant occurredAt,
        String schemaVersion, String idempotencyKey,
        Long customerId, Long membershipId) implements IntegrationEvent {
}
