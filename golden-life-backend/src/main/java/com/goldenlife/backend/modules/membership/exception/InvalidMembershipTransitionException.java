package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidMembershipTransitionException extends BusinessRuleException {
    public InvalidMembershipTransitionException(String message) {
        super(message);
    }
}
