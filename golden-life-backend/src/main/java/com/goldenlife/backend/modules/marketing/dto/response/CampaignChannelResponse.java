package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.CampaignChannelStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CampaignChannelResponse(
        Long campaignChannelId,
        Long campaignId,
        Long channelId,
        String channelName,
        String channelCode,
        String channelCampaignReference,
        CampaignChannelStatus channelStatus,
        BigDecimal channelBudget,
        BigDecimal actualSpend,
        LocalDateTime scheduledStartAt,
        LocalDateTime scheduledEndAt,
        LocalDateTime launchedAt,
        LocalDateTime completedAt,
        LocalDateTime createdAt
) {}
