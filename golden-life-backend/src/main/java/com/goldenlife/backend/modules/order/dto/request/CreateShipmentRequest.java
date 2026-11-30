package com.goldenlife.backend.modules.order.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateShipmentRequest(
        @NotNull(message = "Warehouse ID is required")
        @Positive(message = "Warehouse ID must be positive")
        Long warehouseId,

        @Size(max = 150, message = "Delivery partner cannot exceed 150 characters")
        String deliveryPartner,

        @Size(max = 150, message = "Tracking number cannot exceed 150 characters")
        String trackingNumber,

        @Size(max = 500, message = "Tracking URL cannot exceed 500 characters")
        String trackingUrl,

        LocalDateTime expectedDeliveryAt,

        @Size(max = 1000, message = "Dispatch notes cannot exceed 1000 characters")
        String dispatchNotes
) {
}
