package com.goldenlife.backend.modules.security.exception;

public class ResourceOwnershipViolationException extends RuntimeException {
    public ResourceOwnershipViolationException(String message) {
        super(message);
    }
}
