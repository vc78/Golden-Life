package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ExpiredBatchException extends BusinessRuleException {
    public ExpiredBatchException(String message) {
        super(message);
    }
}
