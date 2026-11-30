package com.goldenlife.backend.modules.marketing.dto.response;

import com.goldenlife.backend.modules.marketing.enums.ChannelType;

import java.time.LocalDateTime;

public record ChannelResponse(
        Long channelId,
        String channelName,
        String channelCode,
        ChannelType channelType,
        String platformName,
        String channelDescription,
        boolean isActive,
        LocalDateTime createdAt
) {}
