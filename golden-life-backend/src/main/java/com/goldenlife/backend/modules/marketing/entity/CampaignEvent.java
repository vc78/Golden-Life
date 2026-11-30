package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.CampaignEventType;
import com.goldenlife.backend.modules.marketing.enums.DeviceType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "campaign_events")
public class CampaignEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_event_id")
    private Long campaignEventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marketing_campaign_id", nullable = false)
    private MarketingCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marketing_channel_id")
    private MarketingChannel channel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private CampaignEventType eventType;

    @Column(name = "event_reference", length = 150)
    private String eventReference;

    @Column(name = "session_reference", length = 150)
    private String sessionReference;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "event_data", columnDefinition = "json")
    private Map<String, Object> eventData;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type")
    private DeviceType deviceType;

    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public CampaignEvent() {}

    public Long getCampaignEventId() { return campaignEventId; }

    public MarketingCampaign getCampaign() { return campaign; }
    public void setCampaign(MarketingCampaign campaign) { this.campaign = campaign; }

    public MarketingChannel getChannel() { return channel; }
    public void setChannel(MarketingChannel channel) { this.channel = channel; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public CampaignEventType getEventType() { return eventType; }
    public void setEventType(CampaignEventType eventType) { this.eventType = eventType; }

    public String getEventReference() { return eventReference; }
    public void setEventReference(String eventReference) { this.eventReference = eventReference; }

    public String getSessionReference() { return sessionReference; }
    public void setSessionReference(String sessionReference) { this.sessionReference = sessionReference; }

    public Map<String, Object> getEventData() { return eventData; }
    public void setEventData(Map<String, Object> eventData) { this.eventData = eventData; }

    public DeviceType getDeviceType() { return deviceType; }
    public void setDeviceType(DeviceType deviceType) { this.deviceType = deviceType; }

    public LocalDateTime getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(LocalDateTime eventTimestamp) { this.eventTimestamp = eventTimestamp; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
