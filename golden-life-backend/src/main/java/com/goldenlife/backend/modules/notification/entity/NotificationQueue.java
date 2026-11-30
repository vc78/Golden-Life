package com.goldenlife.backend.modules.notification.entity;

import com.goldenlife.backend.modules.notification.enums.NotificationPriority;
import com.goldenlife.backend.modules.notification.enums.QueueStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_queue")
public class NotificationQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_queue_id")
    private Long notificationQueueId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "notification_id", nullable = false)
    private Notification notification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "notification_recipient_id", nullable = false)
    private NotificationRecipient recipient;

    @Enumerated(EnumType.STRING)
    @Column(name = "queue_status", nullable = false)
    private QueueStatus queueStatus = QueueStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private NotificationPriority priority = NotificationPriority.NORMAL;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    @Column(name = "maximum_attempts", nullable = false)
    private Integer maximumAttempts = 5;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "processing_started_at")
    private LocalDateTime processingStartedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "worker_identifier", length = 100)
    private String workerIdentifier;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getNotificationQueueId() { return notificationQueueId; }
    public Notification getNotification() { return notification; }
    public void setNotification(Notification notification) { this.notification = notification; }
    public NotificationRecipient getRecipient() { return recipient; }
    public void setRecipient(NotificationRecipient recipient) { this.recipient = recipient; }
    public QueueStatus getQueueStatus() { return queueStatus; }
    public void setQueueStatus(QueueStatus queueStatus) { this.queueStatus = queueStatus; }
    public NotificationPriority getPriority() { return priority; }
    public void setPriority(NotificationPriority priority) { this.priority = priority; }
    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }
    public Integer getMaximumAttempts() { return maximumAttempts; }
    public void setMaximumAttempts(Integer maximumAttempts) { this.maximumAttempts = maximumAttempts; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public LocalDateTime getProcessingStartedAt() { return processingStartedAt; }
    public void setProcessingStartedAt(LocalDateTime processingStartedAt) { this.processingStartedAt = processingStartedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getWorkerIdentifier() { return workerIdentifier; }
    public void setWorkerIdentifier(String workerIdentifier) { this.workerIdentifier = workerIdentifier; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
