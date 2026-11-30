package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.CampaignChannelStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaign_channels")
public class CampaignChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_channel_id")
    private Long campaignChannelId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marketing_campaign_id", nullable = false)
    private MarketingCampaign campaign;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marketing_channel_id", nullable = false)
    private MarketingChannel channel;

    @Column(name = "channel_campaign_reference", length = 255)
    private String channelCampaignReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_status", nullable = false)
    private CampaignChannelStatus channelStatus = CampaignChannelStatus.PLANNED;

    @Column(name = "channel_budget", nullable = false, precision = 14, scale = 2)
    private BigDecimal channelBudget = BigDecimal.ZERO;

    @Column(name = "actual_spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal actualSpend = BigDecimal.ZERO;

    @Column(name = "scheduled_start_at")
    private LocalDateTime scheduledStartAt;

    @Column(name = "scheduled_end_at")
    private LocalDateTime scheduledEndAt;

    @Column(name = "launched_at")
    private LocalDateTime launchedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public CampaignChannel() {}

    public Long getCampaignChannelId() { return campaignChannelId; }

    public MarketingCampaign getCampaign() { return campaign; }
    public void setCampaign(MarketingCampaign campaign) { this.campaign = campaign; }

    public MarketingChannel getChannel() { return channel; }
    public void setChannel(MarketingChannel channel) { this.channel = channel; }

    public String getChannelCampaignReference() { return channelCampaignReference; }
    public void setChannelCampaignReference(String channelCampaignReference) { this.channelCampaignReference = channelCampaignReference; }

    public CampaignChannelStatus getChannelStatus() { return channelStatus; }
    public void setChannelStatus(CampaignChannelStatus channelStatus) { this.channelStatus = channelStatus; }

    public BigDecimal getChannelBudget() { return channelBudget; }
    public void setChannelBudget(BigDecimal channelBudget) { this.channelBudget = channelBudget; }

    public BigDecimal getActualSpend() { return actualSpend; }
    public void setActualSpend(BigDecimal actualSpend) { this.actualSpend = actualSpend; }

    public LocalDateTime getScheduledStartAt() { return scheduledStartAt; }
    public void setScheduledStartAt(LocalDateTime scheduledStartAt) { this.scheduledStartAt = scheduledStartAt; }

    public LocalDateTime getScheduledEndAt() { return scheduledEndAt; }
    public void setScheduledEndAt(LocalDateTime scheduledEndAt) { this.scheduledEndAt = scheduledEndAt; }

    public LocalDateTime getLaunchedAt() { return launchedAt; }
    public void setLaunchedAt(LocalDateTime launchedAt) { this.launchedAt = launchedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
