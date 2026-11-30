package com.goldenlife.backend.modules.security.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class SecurityPolicyViolationException extends BusinessRuleException {
    public SecurityPolicyViolationException(String message) {
        super(message);
    }
}
