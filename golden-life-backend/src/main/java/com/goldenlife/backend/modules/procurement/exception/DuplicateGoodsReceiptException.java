package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateGoodsReceiptException extends DuplicateResourceException {
    public DuplicateGoodsReceiptException(String message) {
        super(message);
    }
}
