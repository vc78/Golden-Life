package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.CampaignStatus;
import com.goldenlife.backend.modules.marketing.enums.CampaignType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UpdateCampaignRequest(
        @Size(max = 200) String campaignName,
        @Size(max = 2000) String campaignDescription,
        CampaignType campaignType,
        CampaignStatus campaignStatus,
        LocalDateTime startDate,
        LocalDateTime endDate,
        @DecimalMin("0.00") BigDecimal budget,
        Integer targetCustomerCount
) {}
