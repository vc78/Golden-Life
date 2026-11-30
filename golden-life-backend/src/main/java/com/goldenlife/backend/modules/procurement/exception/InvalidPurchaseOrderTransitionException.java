package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidPurchaseOrderTransitionException extends BusinessRuleException {
    public InvalidPurchaseOrderTransitionException(String message) {
        super(message);
    }
}
