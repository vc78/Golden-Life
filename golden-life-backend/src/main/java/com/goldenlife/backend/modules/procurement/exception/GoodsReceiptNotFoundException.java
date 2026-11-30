package com.goldenlife.backend.modules.procurement.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class GoodsReceiptNotFoundException extends ResourceNotFoundException {
    public GoodsReceiptNotFoundException(String message) {
        super(message);
    }
}
