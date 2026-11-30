package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.CampaignStatus;
import com.goldenlife.backend.modules.marketing.enums.CampaignType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CampaignResponse(
        Long campaignId,
        String campaignName,
        String campaignCode,
        String campaignDescription,
        CampaignType campaignType,
        CampaignStatus campaignStatus,
        LocalDateTime startDate,
        LocalDateTime endDate,
        BigDecimal budget,
        BigDecimal actualSpend,
        Integer targetCustomerCount,
        Long createdByUserId,
        String createdByName,
        Long approvedByUserId,
        LocalDateTime approvedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
