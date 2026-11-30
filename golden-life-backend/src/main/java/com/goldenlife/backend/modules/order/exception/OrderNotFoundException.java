package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class OrderNotFoundException extends ResourceNotFoundException {
    public OrderNotFoundException(String message) {
        super(message);
    }
}
