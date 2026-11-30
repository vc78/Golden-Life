package com.goldenlife.backend.modules.inventory.exception;

public class InventoryConcurrencyException extends RuntimeException {
    public InventoryConcurrencyException(String message) {
        super(message);
    }

    public InventoryConcurrencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
