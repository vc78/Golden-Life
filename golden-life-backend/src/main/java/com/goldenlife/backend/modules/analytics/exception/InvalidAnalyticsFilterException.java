package com.goldenlife.backend.modules.analytics.exception;

import com.goldenlife.backend.common.exception.BusinessRuleException;

public class InvalidAnalyticsFilterException extends BusinessRuleException {
    public InvalidAnalyticsFilterException(String message) {
        super(message);
    }
}
