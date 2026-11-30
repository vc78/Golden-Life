package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class ProcurementValidationException extends BusinessRuleException {
    public ProcurementValidationException(String message) {
        super(message);
    }
}
