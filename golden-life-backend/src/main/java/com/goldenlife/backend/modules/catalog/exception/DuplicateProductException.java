package com.goldenlife.backend.modules.catalog.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateProductException extends DuplicateResourceException {
    public DuplicateProductException(String message) {
        super(message);
    }
}
