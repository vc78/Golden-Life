package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class ProductReviewNotFoundException extends ResourceNotFoundException {
    public ProductReviewNotFoundException(String message) {
        super(message);
    }
}
