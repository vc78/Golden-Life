package com.goldenlife.backend.modules.user.validation;

import java.util.Locale;
import java.util.regex.Pattern;

public final class UserInputNormalizer {

    private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");
    private static final Pattern MULTIPLE_SPACES_PATTERN = Pattern.compile("\\s+");

    private UserInputNormalizer() {
    }

    public static String normalizeName(String rawName) {
        if (rawName == null) {
            return null;
        }
        String trimmed = MULTIPLE_SPACES_PATTERN.matcher(rawName.trim()).replaceAll(" ");
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeEmail(String rawEmail) {
        if (rawEmail == null) {
            return null;
        }
        String trimmed = rawEmail.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String normalizeMobileNumber(String rawMobile) {
        if (rawMobile == null) {
            return null;
        }
        String digits = rawMobile.trim().replaceAll("[\\s\\-()]", "");
        if (digits.startsWith("+91") && digits.length() == 13) {
            digits = digits.substring(3);
        } else if (digits.startsWith("91") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }
        return digits;
    }

    public static boolean isValidIndianMobile(String normalizedMobile) {
        return normalizedMobile != null && INDIAN_MOBILE_PATTERN.matcher(normalizedMobile).matches();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
