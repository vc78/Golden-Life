package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ProductValidationException extends BusinessRuleException {
    public ProductValidationException(String message) {
        super(message);
    }
}
