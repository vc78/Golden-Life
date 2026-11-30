package com.goldenlife.backend.modules.inventory.domain;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

/**
 * Generates collision-resistant business references within the 60-character schema limit.
 */
@Component
public class InventoryReferenceGenerator {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of().withUpperCase();

    public String nextReference(String prefix) {
        byte[] bytes = new byte[4];
        RANDOM.nextBytes(bytes);
        String ref = prefix + LocalDateTime.now().format(TS_FORMAT) + "-" + HEX.formatHex(bytes);
        return ref.length() > 60 ? ref.substring(0, 60) : ref;
    }
}
