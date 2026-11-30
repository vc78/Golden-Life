package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.AssignmentStatus;

import java.time.LocalDateTime;

public record DeliveryAssignmentResponse(
        Long deliveryAssignmentId,
        String assignmentNumber,
        Long orderId,
        Long deliveryPartnerId,
        Long deliveryExecutiveId,
        AssignmentStatus assignmentStatus,
        LocalDateTime assignedAt,
        LocalDateTime acceptedAt,
        LocalDateTime pickedUpAt,
        LocalDateTime deliveredAt,
        LocalDateTime expectedDeliveryAt,
        String deliveryNotes
) {}
