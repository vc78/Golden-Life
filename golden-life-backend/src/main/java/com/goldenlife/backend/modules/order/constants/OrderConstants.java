package com.goldenlife.backend.modules.order.constants;

public final class OrderConstants {

    private OrderConstants() {
    }

    public static final String DEFAULT_CURRENCY_CODE = "INR";
    public static final String DEFAULT_COUNTRY = "India";
    public static final int DEFAULT_RETURN_WINDOW_DAYS = 7;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String PERMISSION_ORDER_VIEW = "ORDER_VIEW";
    public static final String PERMISSION_ORDER_UPDATE = "ORDER_UPDATE";
    public static final String PERMISSION_ORDER_CANCEL = "ORDER_CANCEL";
    public static final String PERMISSION_DELIVERY_VIEW = "DELIVERY_VIEW";
    public static final String PERMISSION_DELIVERY_MANAGE = "DELIVERY_MANAGE";
    public static final String PERMISSION_REFUND_PROCESS = "REFUND_PROCESS";
}
