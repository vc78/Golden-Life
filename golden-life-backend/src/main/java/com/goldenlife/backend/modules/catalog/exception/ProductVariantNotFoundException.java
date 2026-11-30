package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class ProductVariantNotFoundException extends ResourceNotFoundException {
    public ProductVariantNotFoundException(String message) {
        super(message);
    }
}
