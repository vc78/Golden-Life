package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class OrderCancellationNotAllowedException extends BusinessRuleException {
    public OrderCancellationNotAllowedException(String message) {
        super(message);
    }
}
