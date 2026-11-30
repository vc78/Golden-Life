package com.goldenlife.backend.modules.membership.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class BenefitUsageLimitExceededException extends BusinessRuleException {
    public BenefitUsageLimitExceededException(String message) {
        super(message);
    }
}
