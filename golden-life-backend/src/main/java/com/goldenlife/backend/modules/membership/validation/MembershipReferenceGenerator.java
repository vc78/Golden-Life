package com.goldenlife.backend.modules.membership.validation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class MembershipReferenceGenerator {

    private static final DateTimeFormatter COMPACT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private MembershipReferenceGenerator() {
    }

    public static String generate(String prefix) {
        String datePart = LocalDateTime.now().format(COMPACT_DATE);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return prefix + "-" + datePart + "-" + random;
    }
}
