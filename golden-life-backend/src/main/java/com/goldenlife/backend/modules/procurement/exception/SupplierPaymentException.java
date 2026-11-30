package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class SupplierPaymentException extends BusinessRuleException {
    public SupplierPaymentException(String message) {
        super(message);
    }
}
