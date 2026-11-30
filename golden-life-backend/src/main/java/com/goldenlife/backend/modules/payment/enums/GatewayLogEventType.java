package com.goldenlife.backend.modules.payment.enums;

public enum GatewayLogEventType {
    ORDER_CREATE_REQUEST,
    ORDER_CREATE_RESPONSE,
    PAYMENT_CALLBACK,
    PAYMENT_VERIFICATION,
    CAPTURE_REQUEST,
    CAPTURE_RESPONSE,
    REFUND_REQUEST,
    REFUND_RESPONSE,
    WEBHOOK_RECEIVED,
    API_ERROR,
    OTHER
}
