package com.goldenlife.backend.common.constants;

/**
 * Reusable validation message constants shared across modules.
 */
public final class ValidationMessages {

    private ValidationMessages() {
    }

    public static final String REQUIRED_FIELD = "This field is required";
    public static final String INVALID_EMAIL = "Must be a valid email address";
    public static final String INVALID_MOBILE_NUMBER = "Must be a valid 10-digit Indian mobile number";
    public static final String INVALID_DATE_RANGE = "End date must be on or after start date";
    public static final String INVALID_IDENTIFIER = "Identifier contains invalid characters";
    public static final String MUST_BE_POSITIVE = "Value must be greater than zero";
    public static final String MUST_BE_NON_NEGATIVE = "Value must be zero or greater";
}
