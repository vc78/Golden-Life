package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateSupplierException extends DuplicateResourceException {
    public DuplicateSupplierException(String message) {
        super(message);
    }
}
