package com.goldenlife.backend.integration.event.consumer;

import com.goldenlife.backend.integration.event.definition.IntegrationEvent;
import com.goldenlife.backend.integration.idempotency.InMemoryIdempotencyRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class IntegrationEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(IntegrationEventConsumer.class);
    private final InMemoryIdempotencyRegistry idempotencyRegistry;

    public IntegrationEventConsumer(InMemoryIdempotencyRegistry idempotencyRegistry) {
        this.idempotencyRegistry = idempotencyRegistry;
    }

    @EventListener
    public void onIntegrationEvent(IntegrationEvent event) {
        if (!idempotencyRegistry.markHandled(event.idempotencyKey())) {
            log.debug("Duplicate integration event ignored: eventType={}, aggregateId={} ",
                    event.eventType(), event.aggregateId());
            return;
        }
        log.debug("Integration event received: eventType={}, source={}, aggregateId={} ",
                event.eventType(), event.sourceModule(), event.aggregateId());
    }
}
