package com.goldenlife.backend.integration.idempotency;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryIdempotencyRegistry {
    private final Set<String> publishedKeys = ConcurrentHashMap.newKeySet();
    private final Set<String> handledKeys = ConcurrentHashMap.newKeySet();

    public boolean markPublished(String key) {
        if (key == null || key.isBlank())
            throw new IllegalArgumentException("idempotency key is required");
        return publishedKeys.add(key);
    }

    public boolean markHandled(String key) {
        if (key == null || key.isBlank())
            throw new IllegalArgumentException("idempotency key is required");
        return handledKeys.add(key);
    }

    public boolean isPublished(String key) {
        return publishedKeys.contains(key);
    }

    public boolean isHandled(String key) {
        return handledKeys.contains(key);
    }
}
