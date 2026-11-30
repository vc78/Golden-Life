package com.goldenlife.backend.modules.notification.entity;

import com.goldenlife.backend.modules.notification.enums.ChannelStatus;
import com.goldenlife.backend.modules.notification.enums.ChannelType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_channels")
public class NotificationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_channel_id")
    private Long notificationChannelId;

    @Column(name = "channel_name", nullable = false, length = 100)
    private String channelName;

    @Column(name = "channel_code", nullable = false, length = 50, unique = true)
    private String channelCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_type", nullable = false)
    private ChannelType channelType;

    @Column(name = "provider_name", length = 100)
    private String providerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_status", nullable = false)
    private ChannelStatus channelStatus = ChannelStatus.INACTIVE;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getNotificationChannelId() { return notificationChannelId; }
    public String getChannelName() { return channelName; }
    public void setChannelName(String channelName) { this.channelName = channelName; }
    public String getChannelCode() { return channelCode; }
    public void setChannelCode(String channelCode) { this.channelCode = channelCode; }
    public ChannelType getChannelType() { return channelType; }
    public void setChannelType(ChannelType channelType) { this.channelType = channelType; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public ChannelStatus getChannelStatus() { return channelStatus; }
    public void setChannelStatus(ChannelStatus channelStatus) { this.channelStatus = channelStatus; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
