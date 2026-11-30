package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class PurchaseOrderNotFoundException extends ResourceNotFoundException {
    public PurchaseOrderNotFoundException(String message) {
        super(message);
    }
}
