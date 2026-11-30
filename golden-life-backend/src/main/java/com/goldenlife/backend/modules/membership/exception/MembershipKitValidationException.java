package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class MembershipKitValidationException extends BusinessRuleException {
    public MembershipKitValidationException(String message) {
        super(message);
    }
}
