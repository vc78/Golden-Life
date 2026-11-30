package com.goldenlife.backend.integration.contract.delivery;

public interface DeliveryContract {
    record DeliveryCreateRequest(Long orderId, Long shipmentId, String idempotencyKey) {
        public DeliveryCreateRequest {
            if (orderId == null || orderId <= 0)
                throw new IllegalArgumentException("orderId is invalid");
            if (shipmentId == null || shipmentId <= 0)
                throw new IllegalArgumentException("shipmentId is invalid");
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
        }
    }

    record DeliveryResult(boolean created, Long deliveryAssignmentId, String status) {
    }

    DeliveryResult create(DeliveryCreateRequest request);
}
