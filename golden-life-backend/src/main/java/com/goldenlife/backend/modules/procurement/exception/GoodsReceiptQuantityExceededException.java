package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class GoodsReceiptQuantityExceededException extends BusinessRuleException {
    public GoodsReceiptQuantityExceededException(String message) {
        super(message);
    }
}
