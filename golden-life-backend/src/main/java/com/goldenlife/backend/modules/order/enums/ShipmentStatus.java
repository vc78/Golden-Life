package com.goldenlife.backend.modules.order.enums;

public enum ShipmentStatus {
    PENDING,
    READY_FOR_DISPATCH,
    DISPATCHED,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELIVERY_FAILED,
    RETURN_TO_ORIGIN,
    CANCELLED
}
