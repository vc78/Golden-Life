package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryExecutiveNotFoundException extends ResourceNotFoundException {
    public DeliveryExecutiveNotFoundException(String message) {
        super(message);
    }
}
