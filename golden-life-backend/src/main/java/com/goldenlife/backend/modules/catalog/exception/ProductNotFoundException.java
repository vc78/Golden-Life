package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class ProductNotFoundException extends ResourceNotFoundException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
