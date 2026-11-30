package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class InventoryNotFoundException extends ResourceNotFoundException {
    public InventoryNotFoundException(String message) {
        super(message);
    }
}
