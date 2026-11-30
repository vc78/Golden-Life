package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidProductPriceException extends BusinessRuleException {
    public InvalidProductPriceException(String message) {
        super(message);
    }
}
