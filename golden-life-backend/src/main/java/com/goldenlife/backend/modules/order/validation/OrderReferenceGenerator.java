package com.goldenlife.backend.modules.order.validation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.UUID;

public final class OrderReferenceGenerator {

    private static final DateTimeFormatter COMPACT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private OrderReferenceGenerator() {
    }

    public static String generateOrderNumber(Long userId, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            String normalized = userId + ":" + idempotencyKey.trim();
            return "GL-IDEM-" + sha256Hex(normalized).substring(0, 24).toUpperCase();
        }
        return generateReference("GL-ORD");
    }

    public static String generateReference(String prefix) {
        String datePart = LocalDateTime.now().format(COMPACT_DATE);
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return prefix + "-" + datePart + "-" + randomPart;
    }

    private static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }
}
