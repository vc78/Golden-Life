package com.goldenlife.backend.modules.user.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateUserException extends DuplicateResourceException {
    public DuplicateUserException(String message) {
        super(message);
    }
}
