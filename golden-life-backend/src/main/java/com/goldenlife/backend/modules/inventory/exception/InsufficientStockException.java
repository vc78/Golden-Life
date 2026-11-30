package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InsufficientStockException extends BusinessRuleException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
