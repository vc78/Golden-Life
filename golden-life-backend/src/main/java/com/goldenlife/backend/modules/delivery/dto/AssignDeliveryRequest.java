package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.AssignmentStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AssignDeliveryRequest(
        @NotNull Long orderId,
        @NotNull Long deliveryPartnerId,
        @NotNull Long deliveryExecutiveId,
        LocalDateTime expectedDeliveryAt,
        String deliveryNotes
) {}
