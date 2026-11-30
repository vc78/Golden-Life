package com.goldenlife.backend.modules.auth.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class SessionNotFoundException extends ResourceNotFoundException {
    public SessionNotFoundException(String message) {
        super(message);
    }
}
