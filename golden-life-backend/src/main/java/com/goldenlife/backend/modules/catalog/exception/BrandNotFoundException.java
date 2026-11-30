package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class BrandNotFoundException extends ResourceNotFoundException {
    public BrandNotFoundException(String message) {
        super(message);
    }
}
