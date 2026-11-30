package com.goldenlife.backend.modules.payment.service;

import com.goldenlife.backend.modules.payment.dto.response.WebhookEventResponse;

public interface PaymentWebhookService {

    WebhookEventResponse processWebhook(
            String provider,
            String rawPayload,
            String signatureHeader,
            String eventIdHeader,
            String timestampHeader
    );
}
