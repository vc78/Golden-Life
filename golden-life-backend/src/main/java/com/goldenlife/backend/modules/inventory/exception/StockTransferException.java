package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class StockTransferException extends BusinessRuleException {
    public StockTransferException(String message) {
        super(message);
    }
}
