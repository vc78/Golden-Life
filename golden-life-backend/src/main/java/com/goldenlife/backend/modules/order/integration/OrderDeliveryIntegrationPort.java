package com.goldenlife.backend.modules.order.integration;

import com.goldenlife.backend.modules.order.enums.ShipmentStatus;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Integration contract with the Delivery module for shipment dispatch and status sync.
 */
public interface OrderDeliveryIntegrationPort {

    Optional<DeliverySyncSnapshot> fetchLatestShipmentStatus(String shipmentReference);

    record DeliverySyncSnapshot(
            ShipmentStatus status,
            String deliveryPartner,
            String trackingNumber,
            String trackingUrl,
            String deliveredTo,
            String deliveryProofUrl,
            LocalDateTime deliveredAt,
            String failureReason
    ) {
    }
}
