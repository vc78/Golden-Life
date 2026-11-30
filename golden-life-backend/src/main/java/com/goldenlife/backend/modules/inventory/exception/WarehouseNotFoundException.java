package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class WarehouseNotFoundException extends ResourceNotFoundException {
    public WarehouseNotFoundException(String message) {
        super(message);
    }
}
