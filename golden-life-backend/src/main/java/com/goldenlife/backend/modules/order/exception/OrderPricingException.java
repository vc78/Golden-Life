package com.goldenlife.backend.modules.order.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class OrderPricingException extends BusinessRuleException {
    public OrderPricingException(String message) {
        super(message);
    }
}
