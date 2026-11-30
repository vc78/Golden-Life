package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidDeliveryTransitionException extends BusinessRuleException {
    public InvalidDeliveryTransitionException(String message) {
        super(message);
    }
}
