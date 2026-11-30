package com.goldenlife.backend.modules.security.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class RoleNotFoundException extends ResourceNotFoundException {
    public RoleNotFoundException(String message) {
        super(message);
    }
}
