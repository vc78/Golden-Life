package com.goldenlife.backend.modules.payment.exception;

public class PaymentOwnershipException extends RuntimeException {
    public PaymentOwnershipException(String message) {
        super(message);
    }
}
