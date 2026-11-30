package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class GatewayVerificationException extends BusinessRuleException {
    public GatewayVerificationException(String message) {
        super(message);
    }
}
