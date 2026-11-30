package com.goldenlife.backend.modules.security.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class PermissionNotFoundException extends ResourceNotFoundException {
    public PermissionNotFoundException(String message) {
        super(message);
    }
}
