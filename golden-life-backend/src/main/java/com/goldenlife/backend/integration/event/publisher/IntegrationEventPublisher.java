package com.goldenlife.backend.integration.event.publisher;

import com.goldenlife.backend.integration.event.definition.IntegrationEvent;

public interface IntegrationEventPublisher {
    void publish(IntegrationEvent event);
}
