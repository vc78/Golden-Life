package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class RefundAmountExceededException extends BusinessRuleException {
    public RefundAmountExceededException(String message) {
        super(message);
    }
}
