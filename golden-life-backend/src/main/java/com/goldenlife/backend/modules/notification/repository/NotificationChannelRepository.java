package com.goldenlife.backend.modules.notification.repository;

import com.goldenlife.backend.modules.notification.entity.NotificationChannel;
import com.goldenlife.backend.modules.notification.enums.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, Long> {
    Optional<NotificationChannel> findByChannelCode(String channelCode);
    Optional<NotificationChannel> findFirstByChannelTypeOrderByIsDefaultDesc(ChannelType channelType);
}
