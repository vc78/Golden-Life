package com.goldenlife.backend.integration.contract.notification;

public interface NotificationPublishContract {
    record NotificationRequest(String idempotencyKey, Long recipientUserId, String channel, String templateCode,
            String aggregateType, String aggregateId) {
        public NotificationRequest {
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
            if (recipientUserId == null || recipientUserId <= 0)
                throw new IllegalArgumentException("recipientUserId is invalid");
            if (templateCode == null || templateCode.isBlank())
                throw new IllegalArgumentException("templateCode is required");
        }
    }

    record NotificationResult(boolean queued, Long notificationId) {
    }

    NotificationResult publish(NotificationRequest request);
}
