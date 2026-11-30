package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryPartnerNotFoundException extends ResourceNotFoundException {
    public DeliveryPartnerNotFoundException(String message) {
        super(message);
    }
}
