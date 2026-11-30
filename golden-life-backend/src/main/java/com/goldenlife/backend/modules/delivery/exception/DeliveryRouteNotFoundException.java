package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryRouteNotFoundException extends ResourceNotFoundException {
    public DeliveryRouteNotFoundException(String message) {
        super(message);
    }
}
