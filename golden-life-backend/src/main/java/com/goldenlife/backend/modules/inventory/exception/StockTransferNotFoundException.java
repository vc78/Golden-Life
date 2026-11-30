package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class StockTransferNotFoundException extends ResourceNotFoundException {
    public StockTransferNotFoundException(String message) {
        super(message);
    }
}
