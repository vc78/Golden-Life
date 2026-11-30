package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class MembershipBenefitUnavailableException extends BusinessRuleException {
    public MembershipBenefitUnavailableException(String message) {
        super(message);
    }
}
