package com.goldenlife.backend.modules.user.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidUserStatusException extends BusinessRuleException {
    public InvalidUserStatusException(String message) {
        super(message);
    }
}
