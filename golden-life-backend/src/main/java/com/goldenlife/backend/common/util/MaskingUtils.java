package com.goldenlife.backend.common.util;

/**
 * Utility for redacting sensitive fields (mobile numbers, emails, tokens) before logging.
 */
public final class MaskingUtils {

    private MaskingUtils() {
    }

    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 4) {
            return "****";
        }
        return "******" + mobile.substring(mobile.length() - 4);
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "****";
        }
        int atIdx = email.indexOf('@');
        if (atIdx <= 1) {
            return "*" + email.substring(atIdx);
        }
        return email.charAt(0) + "***" + email.substring(atIdx - 1);
    }

    public static String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "[EMPTY]";
        }
        return "[REDACTED]";
    }
}
