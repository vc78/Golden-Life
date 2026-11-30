package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidOrderStatusTransitionException extends BusinessRuleException {
    public InvalidOrderStatusTransitionException(String message) {
        super(message);
    }
}
