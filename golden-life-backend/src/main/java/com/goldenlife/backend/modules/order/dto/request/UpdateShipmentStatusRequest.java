package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateShipmentStatusRequest(
        @NotNull(message = "Shipment status is required")
        ShipmentStatus status,

        @Size(max = 150, message = "Tracking number cannot exceed 150 characters")
        String trackingNumber,

        @Size(max = 500, message = "Tracking URL cannot exceed 500 characters")
        String trackingUrl,

        @Size(max = 150, message = "Delivered-to name cannot exceed 150 characters")
        String deliveredTo,

        @Size(max = 500, message = "Delivery proof URL cannot exceed 500 characters")
        String deliveryProofUrl,

        @Size(max = 500, message = "Failure reason cannot exceed 500 characters")
        String failureReason
) {
}
