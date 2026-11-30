package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class InventoryBatchNotFoundException extends ResourceNotFoundException {
    public InventoryBatchNotFoundException(String message) {
        super(message);
    }
}
