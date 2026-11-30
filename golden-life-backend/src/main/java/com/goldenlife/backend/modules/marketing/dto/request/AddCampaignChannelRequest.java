package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.CampaignChannelStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AddCampaignChannelRequest(
        @NotNull Long channelId,
        String channelCampaignReference,
        @DecimalMin("0.00") BigDecimal channelBudget,
        LocalDateTime scheduledStartAt,
        LocalDateTime scheduledEndAt
) {}
