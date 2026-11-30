package com.goldenlife.backend.integration.event.publisher;

import com.goldenlife.backend.integration.event.definition.IntegrationEvent;
import com.goldenlife.backend.integration.idempotency.InMemoryIdempotencyRegistry;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringIntegrationEventPublisher implements IntegrationEventPublisher {
    private final ApplicationEventPublisher applicationEventPublisher;
    private final InMemoryIdempotencyRegistry idempotencyRegistry;

    public SpringIntegrationEventPublisher(ApplicationEventPublisher applicationEventPublisher,
            InMemoryIdempotencyRegistry idempotencyRegistry) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.idempotencyRegistry = idempotencyRegistry;
    }

    @Override
    public void publish(IntegrationEvent event) {
        if (event == null)
            throw new IllegalArgumentException("event is required");
        if (event.idempotencyKey() == null || event.idempotencyKey().isBlank())
            throw new IllegalArgumentException("idempotencyKey is required");
        if (!idempotencyRegistry.markPublished(event.idempotencyKey()))
            return;
        applicationEventPublisher.publishEvent(event);
    }
}
