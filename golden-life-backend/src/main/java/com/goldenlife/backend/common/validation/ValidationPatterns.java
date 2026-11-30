package com.goldenlife.backend.common.validation;

/**
 * Shared regex patterns for input validation.
 */
public final class ValidationPatterns {

    private ValidationPatterns() {
    }

    /** 10-digit Indian mobile number starting with 6, 7, 8, or 9. */
    public static final String INDIAN_MOBILE_REGEX = "^[6-9][0-9]{9}$";

    /** Safe alphanumeric/code identifier (letters, digits, underscore, hyphen). */
    public static final String SAFE_IDENTIFIER_REGEX = "^[A-Za-z0-9_-]+$";

    /** Standard RFC-style email pattern for programmatic checks. */
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
}
