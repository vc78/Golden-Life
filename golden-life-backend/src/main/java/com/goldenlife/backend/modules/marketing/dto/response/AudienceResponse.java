package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.AudienceStatus;
import com.goldenlife.backend.modules.marketing.enums.AudienceType;

import java.time.LocalDateTime;
import java.util.Map;

public record AudienceResponse(
        Long audienceId,
        Long campaignId,
        String audienceName,
        String audienceDescription,
        AudienceType audienceType,
        Map<String, Object> audienceCriteria,
        Integer estimatedCustomerCount,
        Integer actualCustomerCount,
        boolean consentRequired,
        AudienceStatus audienceStatus,
        LocalDateTime createdAt
) {}
