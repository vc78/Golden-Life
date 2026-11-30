package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.CampaignEventType;
import com.goldenlife.backend.modules.marketing.enums.DeviceType;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.Map;

public record RecordCampaignEventRequest(
        @NotNull Long campaignId,
        Long channelId,
        @NotNull CampaignEventType eventType,
        String eventReference,
        String sessionReference,
        Map<String, Object> eventData,
        DeviceType deviceType,
        LocalDateTime eventTimestamp
) {}
