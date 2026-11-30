package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class PurchaseOrderApprovalException extends BusinessRuleException {
    public PurchaseOrderApprovalException(String message) {
        super(message);
    }
}
