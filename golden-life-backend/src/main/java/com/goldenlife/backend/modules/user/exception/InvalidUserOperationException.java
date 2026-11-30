package com.goldenlife.backend.modules.user.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidUserOperationException extends BusinessRuleException {
    public InvalidUserOperationException(String message) {
        super(message);
    }
}
