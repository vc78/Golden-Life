package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ProductNotAvailableException extends BusinessRuleException {
    public ProductNotAvailableException(String message) {
        super(message);
    }
}
