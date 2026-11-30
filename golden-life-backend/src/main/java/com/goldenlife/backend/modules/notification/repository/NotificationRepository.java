package com.goldenlife.backend.modules.notification.repository;

import com.goldenlife.backend.modules.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
