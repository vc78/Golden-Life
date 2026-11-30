package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.ChannelType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "marketing_channels")
public class MarketingChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "marketing_channel_id")
    private Long marketingChannelId;

    @Column(name = "channel_name", nullable = false, length = 120, unique = true)
    private String channelName;

    @Column(name = "channel_code", nullable = false, length = 50, unique = true)
    private String channelCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_type", nullable = false)
    private ChannelType channelType;

    @Column(name = "platform_name", length = 120)
    private String platformName;

    @Column(name = "channel_description", length = 500)
    private String channelDescription;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "configuration_reference", length = 255)
    private String configurationReference;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MarketingChannel() {}

    public Long getMarketingChannelId() { return marketingChannelId; }

    public String getChannelName() { return channelName; }
    public void setChannelName(String channelName) { this.channelName = channelName; }

    public String getChannelCode() { return channelCode; }
    public void setChannelCode(String channelCode) { this.channelCode = channelCode; }

    public ChannelType getChannelType() { return channelType; }
    public void setChannelType(ChannelType channelType) { this.channelType = channelType; }

    public String getPlatformName() { return platformName; }
    public void setPlatformName(String platformName) { this.platformName = platformName; }

    public String getChannelDescription() { return channelDescription; }
    public void setChannelDescription(String channelDescription) { this.channelDescription = channelDescription; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getConfigurationReference() { return configurationReference; }
    public void setConfigurationReference(String configurationReference) { this.configurationReference = configurationReference; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
