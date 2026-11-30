package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvoiceGenerationException extends BusinessRuleException {
    public InvoiceGenerationException(String message) {
        super(message);
    }
}
