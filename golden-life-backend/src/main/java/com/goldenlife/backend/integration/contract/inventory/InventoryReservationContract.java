package com.goldenlife.backend.integration.contract.inventory;

import java.math.BigDecimal;
import java.util.Map;

public interface InventoryReservationContract {
    record ReservationRequest(String idempotencyKey, Long customerId, Long orderId,
            Map<Long, BigDecimal> variantQuantities) {
        public ReservationRequest {
            if (idempotencyKey == null || idempotencyKey.isBlank())
                throw new IllegalArgumentException("idempotencyKey is required");
            if (orderId == null || orderId <= 0)
                throw new IllegalArgumentException("orderId is invalid");
            if (variantQuantities == null || variantQuantities.isEmpty())
                throw new IllegalArgumentException("variantQuantities are required");
        }
    }

    record ReservationResult(boolean success, Long reservationId, String failureCode) {
    }

    ReservationResult reserve(ReservationRequest request);

    boolean release(String idempotencyKey, Long orderId, String reason);
}
