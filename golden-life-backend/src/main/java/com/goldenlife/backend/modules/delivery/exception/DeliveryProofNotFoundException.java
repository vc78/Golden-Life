package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryProofNotFoundException extends ResourceNotFoundException {
    public DeliveryProofNotFoundException(String message) {
        super(message);
    }
}
