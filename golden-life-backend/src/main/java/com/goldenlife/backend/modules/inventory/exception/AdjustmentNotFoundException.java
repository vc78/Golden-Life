package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class AdjustmentNotFoundException extends ResourceNotFoundException {
    public AdjustmentNotFoundException(String message) {
        super(message);
    }
}
