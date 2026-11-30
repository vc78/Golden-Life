package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class InventoryAlertNotFoundException extends ResourceNotFoundException {
    public InventoryAlertNotFoundException(String message) {
        super(message);
    }
}
