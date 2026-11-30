package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class ShipmentNotFoundException extends ResourceNotFoundException {
    public ShipmentNotFoundException(String message) {
        super(message);
    }
}
