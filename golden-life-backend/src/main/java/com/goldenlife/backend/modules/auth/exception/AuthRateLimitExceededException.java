package com.goldenlife.backend.modules.auth.exception;

public class AuthRateLimitExceededException extends RuntimeException {
    public AuthRateLimitExceededException(String message) {
        super(message);
    }
}
