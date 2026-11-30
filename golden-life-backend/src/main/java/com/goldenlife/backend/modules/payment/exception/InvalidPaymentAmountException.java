package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidPaymentAmountException extends BusinessRuleException {
    public InvalidPaymentAmountException(String message) {
        super(message);
    }
}
