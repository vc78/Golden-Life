package com.goldenlife.backend.modules.auth.exception;

public class OtpAttemptLimitExceededException extends RuntimeException {
    public OtpAttemptLimitExceededException(String message) {
        super(message);
    }
}
