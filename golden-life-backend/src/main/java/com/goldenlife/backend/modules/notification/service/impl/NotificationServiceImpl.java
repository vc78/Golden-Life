package com.goldenlife.backend.modules.notification.service.impl;

import com.goldenlife.backend.common.exception.ForbiddenOperationException;
import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.integration.contract.notification.NotificationPublishContract;
import com.goldenlife.backend.modules.notification.dto.UserNotificationResponse;
import com.goldenlife.backend.modules.notification.entity.*;
import com.goldenlife.backend.modules.notification.enums.*;
import com.goldenlife.backend.modules.notification.repository.*;
import com.goldenlife.backend.modules.notification.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService, NotificationPublishContract {

    private final NotificationChannelRepository channelRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationQueueRepository queueRepository;

    public NotificationServiceImpl(
            NotificationChannelRepository channelRepository,
            NotificationRepository notificationRepository,
            NotificationRecipientRepository recipientRepository,
            NotificationQueueRepository queueRepository
    ) {
        this.channelRepository = channelRepository;
        this.notificationRepository = notificationRepository;
        this.recipientRepository = recipientRepository;
        this.queueRepository = queueRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserNotificationResponse> getMyNotifications(Long userId, Pageable pageable) {
        return recipientRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public UserNotificationResponse markAsRead(Long userId, Long notificationRecipientId) {
        NotificationRecipient recipient = recipientRepository.findById(notificationRecipientId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationRecipientId));
        if (!recipient.getUserId().equals(userId)) {
            throw new ForbiddenOperationException("Cannot access another user's notification");
        }
        recipient.setReadStatus(ReadStatus.READ);
        if (recipient.getReadAt() == null) {
            recipient.setReadAt(LocalDateTime.now());
        }
        return toResponse(recipientRepository.save(recipient));
    }

    @Override
    @Transactional
    public int processPendingQueue(int batchSize) {
        List<NotificationQueue> pending = queueRepository.findByQueueStatusOrderByScheduledAtAsc(
                QueueStatus.PENDING, PageRequest.of(0, Math.max(1, batchSize)));
        LocalDateTime now = LocalDateTime.now();
        int processed = 0;
        for (NotificationQueue entry : pending) {
            entry.setProcessingStartedAt(now);
            entry.setAttemptCount(entry.getAttemptCount() + 1);
            entry.setQueueStatus(QueueStatus.COMPLETED);
            entry.setCompletedAt(now);
            entry.setWorkerIdentifier("in-app-queue-processor");
            queueRepository.save(entry);

            NotificationRecipient recipient = entry.getRecipient();
            recipient.setDeliveryStatus(NotificationDeliveryStatus.SENT);
            recipient.setSentAt(now);
            recipientRepository.save(recipient);

            Notification notif = entry.getNotification();
            notif.setNotificationStatus(NotificationStatus.SENT);
            notif.setSentAt(now);
            notificationRepository.save(notif);
            processed++;
        }
        return processed;
    }

    @Override
    @Transactional
    public NotificationResult publish(NotificationRequest request) {
        ChannelType channelType = parseChannelType(request.channel());
        NotificationChannel channel = channelRepository
                .findFirstByChannelTypeOrderByIsDefaultDesc(channelType)
                .orElseGet(() -> createDefaultChannel(channelType));

        Notification notification = new Notification();
        notification.setChannel(channel);
        notification.setNotificationTitle(request.templateCode());
        notification.setNotificationBody("Event: " + request.templateCode()
                + " (" + request.aggregateType() + "#" + request.aggregateId() + ")");
        notification.setNotificationType(NotificationType.TRANSACTIONAL);
        notification.setReferenceType(request.aggregateType());
        try {
            if (request.aggregateId() != null) {
                notification.setReferenceId(Long.parseLong(request.aggregateId()));
            }
        } catch (NumberFormatException ignored) {
        }
        notification.setNotificationPriority(NotificationPriority.NORMAL);
        notification.setNotificationStatus(NotificationStatus.PENDING);
        Notification savedNotification = notificationRepository.save(notification);

        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setNotification(savedNotification);
        recipient.setUserId(request.recipientUserId());
        recipient.setDeliveryStatus(NotificationDeliveryStatus.PENDING);
        recipient.setReadStatus(ReadStatus.UNREAD);
        NotificationRecipient savedRecipient = recipientRepository.save(recipient);

        NotificationQueue queueEntry = new NotificationQueue();
        queueEntry.setNotification(savedNotification);
        queueEntry.setRecipient(savedRecipient);
        queueEntry.setQueueStatus(QueueStatus.PENDING);
        queueEntry.setPriority(NotificationPriority.NORMAL);
        queueEntry.setScheduledAt(LocalDateTime.now());
        queueRepository.save(queueEntry);

        return new NotificationResult(true, savedNotification.getNotificationId());
    }

    private ChannelType parseChannelType(String raw) {
        if (raw == null || raw.isBlank()) {
            return ChannelType.IN_APP;
        }
        try {
            return ChannelType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ChannelType.IN_APP;
        }
    }

    private NotificationChannel createDefaultChannel(ChannelType type) {
        String code = "DEFAULT_" + type.name();
        return channelRepository.findByChannelCode(code).orElseGet(() -> {
            NotificationChannel ch = new NotificationChannel();
            ch.setChannelCode(code);
            ch.setChannelName("Default " + type.name() + " Channel");
            ch.setChannelType(type);
            ch.setProviderName("INTERNAL");
            ch.setChannelStatus(ChannelStatus.ACTIVE);
            ch.setDefault(true);
            return channelRepository.save(ch);
        });
    }

    private UserNotificationResponse toResponse(NotificationRecipient r) {
        Notification n = r.getNotification();
        return new UserNotificationResponse(
                r.getNotificationRecipientId(),
                n.getNotificationId(),
                n.getNotificationTitle(),
                n.getNotificationBody(),
                r.getDeliveryStatus(),
                r.getReadStatus(),
                r.getCreatedAt(),
                r.getReadAt()
        );
    }
}
