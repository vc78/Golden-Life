package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class CategoryNotFoundException extends ResourceNotFoundException {
    public CategoryNotFoundException(String message) {
        super(message);
    }
}
