package com.goldenlife.backend.modules.payment.exception;

import com.goldenlife.backend.common.exception.DuplicateResourceException;

public class DuplicateWebhookEventException extends DuplicateResourceException {
    public DuplicateWebhookEventException(String message) {
        super(message);
    }
}
