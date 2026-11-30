package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidStockMovementException extends BusinessRuleException {
    public InvalidStockMovementException(String message) {
        super(message);
    }
}
