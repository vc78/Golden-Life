package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class MembershipNotEligibleException extends BusinessRuleException {
    public MembershipNotEligibleException(String message) {
        super(message);
    }
}
