package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvoiceMatchingException extends BusinessRuleException {
    public InvoiceMatchingException(String message) {
        super(message);
    }
}
