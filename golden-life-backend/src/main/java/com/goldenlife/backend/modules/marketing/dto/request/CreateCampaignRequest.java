package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.CampaignType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateCampaignRequest(
        @NotBlank @Size(max = 200) String campaignName,
        @NotBlank @Size(min = 4, max = 60) String campaignCode,
        @Size(max = 2000) String campaignDescription,
        @NotNull CampaignType campaignType,
        LocalDateTime startDate,
        LocalDateTime endDate,
        @DecimalMin("0.00") BigDecimal budget,
        @Min(1) Integer targetCustomerCount
) {}
