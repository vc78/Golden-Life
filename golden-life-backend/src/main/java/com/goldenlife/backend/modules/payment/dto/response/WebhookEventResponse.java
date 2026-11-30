package com.goldenlife.backend.modules.payment.dto.response;

import com.goldenlife.backend.modules.payment.enums.WebhookProcessingStatus;

import java.time.LocalDateTime;

public record WebhookEventResponse(
        Long webhookEventId,
        String paymentProvider,
        String providerEventId,
        String eventType,
        boolean signatureVerified,
        WebhookProcessingStatus processingStatus,
        boolean duplicateEvent,
        LocalDateTime receivedAt,
        LocalDateTime processedAt
) {
}
