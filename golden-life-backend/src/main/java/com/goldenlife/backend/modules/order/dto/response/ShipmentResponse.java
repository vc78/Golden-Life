package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.ShipmentStatus;

import java.time.LocalDateTime;

public record ShipmentResponse(
        Long shipmentId,
        String shipmentReference,
        Long orderId,
        Long warehouseId,
        ShipmentStatus shipmentStatus,
        String deliveryPartner,
        String trackingNumber,
        String trackingUrl,
        String deliveredTo,
        String deliveryProofUrl,
        String failureReason,
        LocalDateTime expectedDeliveryAt,
        LocalDateTime dispatchedAt,
        LocalDateTime deliveredAt
) {
}
