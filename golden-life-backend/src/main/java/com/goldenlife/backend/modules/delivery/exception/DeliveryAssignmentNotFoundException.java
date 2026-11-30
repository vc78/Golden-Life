package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class DeliveryAssignmentNotFoundException extends ResourceNotFoundException {
    public DeliveryAssignmentNotFoundException(String message) {
        super(message);
    }
}
