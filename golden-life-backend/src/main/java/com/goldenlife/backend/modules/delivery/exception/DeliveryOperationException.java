package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class DeliveryOperationException extends BusinessRuleException {
    public DeliveryOperationException(String message) {
        super(message);
    }
}
