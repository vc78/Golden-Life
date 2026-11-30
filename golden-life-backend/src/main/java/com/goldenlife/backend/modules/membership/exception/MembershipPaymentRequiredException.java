package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class MembershipPaymentRequiredException extends BusinessRuleException {
    public MembershipPaymentRequiredException(String message) {
        super(message);
    }
}
