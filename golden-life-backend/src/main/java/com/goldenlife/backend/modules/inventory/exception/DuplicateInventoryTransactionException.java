package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateInventoryTransactionException extends DuplicateResourceException {
    public DuplicateInventoryTransactionException(String message) {
        super(message);
    }
}
