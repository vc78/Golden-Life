package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class PaymentNotFoundException extends ResourceNotFoundException {
    public PaymentNotFoundException(String message) {
        super(message);
    }
}
