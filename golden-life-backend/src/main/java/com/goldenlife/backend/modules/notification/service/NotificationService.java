package com.goldenlife.backend.modules.notification.service;

import com.goldenlife.backend.modules.notification.dto.UserNotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    Page<UserNotificationResponse> getMyNotifications(Long userId, Pageable pageable);

    UserNotificationResponse markAsRead(Long userId, Long notificationRecipientId);

    int processPendingQueue(int batchSize);
}
