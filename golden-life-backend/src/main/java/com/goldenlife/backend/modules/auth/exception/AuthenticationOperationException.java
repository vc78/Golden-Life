package com.goldenlife.backend.modules.auth.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class AuthenticationOperationException extends BusinessRuleException {
    public AuthenticationOperationException(String message) {
        super(message);
    }
}
