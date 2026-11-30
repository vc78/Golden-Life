package com.goldenlife.backend.modules.delivery.constants;

/**
 * Shared constants, role/permission names, retry limits, and reference prefixes for Delivery.
 */
public final class DeliveryConstants {

    private DeliveryConstants() {
    }

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_DELIVERY_MANAGER = "DELIVERY_MANAGER";
    public static final String ROLE_DELIVERY_EXECUTIVE = "DELIVERY_EXECUTIVE";

    public static final String PERMISSION_DELIVERY_VIEW = "DELIVERY_VIEW";
    public static final String PERMISSION_DELIVERY_MANAGE = "DELIVERY_MANAGE";

    public static final int DEFAULT_MAX_DELIVERY_ATTEMPTS = 3;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String ASSIGNMENT_PREFIX = "ASG-";
    public static final String ROUTE_PREFIX = "RTE-";
}
