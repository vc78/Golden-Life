package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateOrderException extends DuplicateResourceException {
    public DuplicateOrderException(String message) {
        super(message);
    }
}
