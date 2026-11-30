package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class OrderCreationException extends BusinessRuleException {
    public OrderCreationException(String message) {
        super(message);
    }
}
