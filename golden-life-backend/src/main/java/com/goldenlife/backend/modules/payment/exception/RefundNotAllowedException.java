package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class RefundNotAllowedException extends BusinessRuleException {
    public RefundNotAllowedException(String message) {
        super(message);
    }
}
