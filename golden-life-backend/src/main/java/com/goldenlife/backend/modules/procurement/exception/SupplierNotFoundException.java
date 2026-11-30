package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class SupplierNotFoundException extends ResourceNotFoundException {
    public SupplierNotFoundException(String message) {
        super(message);
    }
}
