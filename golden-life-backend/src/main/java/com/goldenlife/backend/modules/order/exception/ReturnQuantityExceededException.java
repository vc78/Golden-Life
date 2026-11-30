package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ReturnQuantityExceededException extends BusinessRuleException {
    public ReturnQuantityExceededException(String message) {
        super(message);
    }
}
