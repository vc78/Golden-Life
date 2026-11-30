package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ReconciliationException extends BusinessRuleException {
    public ReconciliationException(String message) {
        super(message);
    }
}
