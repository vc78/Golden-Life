package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryZoneNotFoundException extends ResourceNotFoundException {
    public DeliveryZoneNotFoundException(String message) {
        super(message);
    }
}
