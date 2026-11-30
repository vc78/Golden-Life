package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class SupplierInvoiceNotFoundException extends ResourceNotFoundException {
    public SupplierInvoiceNotFoundException(String message) {
        super(message);
    }
}
