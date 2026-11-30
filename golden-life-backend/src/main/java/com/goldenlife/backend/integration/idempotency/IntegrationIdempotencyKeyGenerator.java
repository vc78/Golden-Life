package com.goldenlife.backend.integration.idempotency;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.security.MessageDigest;

public final class IntegrationIdempotencyKeyGenerator {
    private IntegrationIdempotencyKeyGenerator() {
    }

    public static String forOperation(String operation, String aggregateType, Long aggregateId, String businessKey) {
        if (operation == null || operation.isBlank())
            throw new IllegalArgumentException("operation is required");
        if (aggregateType == null || aggregateType.isBlank())
            throw new IllegalArgumentException("aggregateType is required");
        if (aggregateId == null || aggregateId <= 0)
            throw new IllegalArgumentException("aggregateId is invalid");
        if (businessKey == null || businessKey.isBlank())
            throw new IllegalArgumentException("businessKey is required");
        try {
            String raw = operation + ':' + aggregateType + ':' + aggregateId + ':' + businessKey;
            return HexFormat.of()
                    .formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)))
                    .substring(0, 32);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate idempotency key", ex);
        }
    }
}
