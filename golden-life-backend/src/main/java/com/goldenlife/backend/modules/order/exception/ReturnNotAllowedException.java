package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ReturnNotAllowedException extends BusinessRuleException {
    public ReturnNotAllowedException(String message) {
        super(message);
    }
}
