package com.goldenlife.backend.modules.order.exception;

public class OrderOwnershipException extends RuntimeException {
    public OrderOwnershipException(String message) {
        super(message);
    }
}
