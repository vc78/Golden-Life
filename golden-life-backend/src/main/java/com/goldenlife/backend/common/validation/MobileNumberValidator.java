package com.goldenlife.backend.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class MobileNumberValidator implements ConstraintValidator<ValidMobileNumber, String> {

    private static final Pattern PATTERN = Pattern.compile(ValidationPatterns.INDIAN_MOBILE_REGEX);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Let @NotBlank / @NotNull handle nullability
        }
        return PATTERN.matcher(value.trim()).matches();
    }
}
