package com.goldenlife.backend.modules.notification.dto;

import com.goldenlife.backend.modules.notification.enums.NotificationDeliveryStatus;
import com.goldenlife.backend.modules.notification.enums.ReadStatus;

import java.time.LocalDateTime;

public record UserNotificationResponse(
        Long notificationRecipientId,
        Long notificationId,
        String title,
        String body,
        NotificationDeliveryStatus deliveryStatus,
        ReadStatus readStatus,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {}
