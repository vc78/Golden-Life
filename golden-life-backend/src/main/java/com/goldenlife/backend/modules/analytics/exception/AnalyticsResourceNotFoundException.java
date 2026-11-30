package com.goldenlife.backend.modules.analytics.exception;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;

public class AnalyticsResourceNotFoundException extends ResourceNotFoundException {
    public AnalyticsResourceNotFoundException(String message) {
        super(message);
    }
}
