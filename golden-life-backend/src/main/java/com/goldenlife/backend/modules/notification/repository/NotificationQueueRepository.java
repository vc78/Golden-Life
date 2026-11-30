package com.goldenlife.backend.modules.notification.repository;

import com.goldenlife.backend.modules.notification.entity.NotificationQueue;
import com.goldenlife.backend.modules.notification.enums.QueueStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationQueueRepository extends JpaRepository<NotificationQueue, Long> {
    List<NotificationQueue> findByQueueStatusOrderByScheduledAtAsc(QueueStatus status, Pageable pageable);
}
