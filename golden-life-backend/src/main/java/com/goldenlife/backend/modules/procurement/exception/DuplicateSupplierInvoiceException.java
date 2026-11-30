package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateSupplierInvoiceException extends DuplicateResourceException {
    public DuplicateSupplierInvoiceException(String message) {
        super(message);
    }
}
