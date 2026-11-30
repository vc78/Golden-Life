package com.goldenlife.backend.modules.delivery.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DeliveryAssignmentConflictException extends DuplicateResourceException {
    public DeliveryAssignmentConflictException(String message) {
        super(message);
    }
}
