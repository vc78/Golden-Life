package com.goldenlife.backend.modules.inventory.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InventoryReservationException extends BusinessRuleException {
    public InventoryReservationException(String message) {
        super(message);
    }
}
