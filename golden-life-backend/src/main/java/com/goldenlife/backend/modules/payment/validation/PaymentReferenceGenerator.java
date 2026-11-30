package com.goldenlife.backend.modules.payment.validation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class PaymentReferenceGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private PaymentReferenceGenerator() {
    }

    public static String generate(String prefix) {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return prefix + "-" + datePart + "-" + random;
    }
}
