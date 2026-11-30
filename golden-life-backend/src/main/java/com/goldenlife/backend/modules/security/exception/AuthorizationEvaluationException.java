package com.goldenlife.backend.modules.security.exception;

public class AuthorizationEvaluationException extends RuntimeException {
    public AuthorizationEvaluationException(String message) {
        super(message);
    }
}
