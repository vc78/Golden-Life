package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InventoryAdjustmentException extends BusinessRuleException {
    public InventoryAdjustmentException(String message) {
        super(message);
    }
}
