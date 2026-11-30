package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class WarehouseLocationNotFoundException extends ResourceNotFoundException {
    public WarehouseLocationNotFoundException(String message) {
        super(message);
    }
}
