package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class PaymentAlreadyCompletedException extends DuplicateResourceException {
    public PaymentAlreadyCompletedException(String message) {
        super(message);
    }
}
