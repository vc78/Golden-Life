package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidPaymentStateException extends BusinessRuleException {
    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
