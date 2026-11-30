package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class DeliveryProofValidationException extends BusinessRuleException {
    public DeliveryProofValidationException(String message) {
        super(message);
    }
}
