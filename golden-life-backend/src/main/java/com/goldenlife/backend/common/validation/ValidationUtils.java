package com.goldenlife.backend.common.validation;

import com.goldenlife.backend.common.exception.InvalidRequestException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Reusable programmatic validation helpers for service-layer checks.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(ValidationPatterns.EMAIL_REGEX);
    private static final Pattern MOBILE_PATTERN = Pattern.compile(ValidationPatterns.INDIAN_MOBILE_REGEX);
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile(ValidationPatterns.SAFE_IDENTIFIER_REGEX);

    private ValidationUtils() {
    }

    public static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException(fieldName + " is required");
        }
        return value.trim();
    }

    public static String requireLength(String value, String fieldName, int min, int max) {
        String trimmed = requireNonBlank(value, fieldName);
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(fieldName + " length must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    public static void validateEmail(String email, String fieldName) {
        String trimmed = requireNonBlank(email, fieldName);
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidRequestException(fieldName + " must be a valid email address");
        }
    }

    public static void validateMobileNumber(String mobile, String fieldName) {
        String trimmed = requireNonBlank(mobile, fieldName);
        if (!MOBILE_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidRequestException(fieldName + " must be a valid 10-digit Indian mobile number");
        }
    }

    public static void validateSafeIdentifier(String identifier, String fieldName) {
        String trimmed = requireNonBlank(identifier, fieldName);
        if (!IDENTIFIER_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidRequestException(fieldName + " contains invalid characters");
        }
    }

    public static BigDecimal requirePositiveAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException(fieldName + " must be greater than zero");
        }
        return amount;
    }

    public static BigDecimal requireNonNegativeAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidRequestException(fieldName + " must be zero or greater");
        }
        return amount;
    }

    public static long requirePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(fieldName + " must be a positive identifier");
        }
        return id;
    }

    public static void validateDateRange(LocalDate startDate, LocalDate endDate, String fieldPrefix) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new InvalidRequestException(fieldPrefix + " end date must be on or after start date");
        }
    }

    public static void validateDateTimeRange(LocalDateTime startDateTime, LocalDateTime endDateTime, String fieldPrefix) {
        if (startDateTime != null && endDateTime != null && endDateTime.isBefore(startDateTime)) {
            throw new InvalidRequestException(fieldPrefix + " end date/time must be on or after start date/time");
        }
    }
}
