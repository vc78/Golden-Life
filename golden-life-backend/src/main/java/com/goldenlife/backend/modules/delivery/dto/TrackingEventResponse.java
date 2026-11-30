package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.TrackingEventSource;
import com.goldenlife.backend.modules.delivery.enums.TrackingEventType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TrackingEventResponse(
        Long trackingEventId,
        Long deliveryAssignmentId,
        TrackingEventType eventType,
        String eventDescription,
        String locationDescription,
        BigDecimal latitude,
        BigDecimal longitude,
        TrackingEventSource eventSource,
        LocalDateTime eventTime
) {}
