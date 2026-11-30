package com.goldenlife.backend.modules.support.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class SupportException extends BusinessRuleException {
    public SupportException(String message) {
        super(message);
    }
}
