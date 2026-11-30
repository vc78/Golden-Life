package com.goldenlife.backend.modules.user.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
