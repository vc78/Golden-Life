package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class PaymentInitiationException extends BusinessRuleException {
    public PaymentInitiationException(String message) {
        super(message);
    }
}
