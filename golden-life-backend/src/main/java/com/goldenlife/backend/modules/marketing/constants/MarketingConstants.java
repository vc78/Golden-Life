package com.goldenlife.backend.modules.marketing.constants;

public final class MarketingConstants {

    private MarketingConstants() {}

    public static final int CAMPAIGN_CODE_MIN_LENGTH = 4;
    public static final int CAMPAIGN_CODE_MAX_LENGTH = 60;

    public static final int COUPON_CODE_MIN_LENGTH = 3;
    public static final int COUPON_CODE_MAX_LENGTH = 80;

    public static final int PROMOTION_CODE_MIN_LENGTH = 3;
    public static final int PROMOTION_CODE_MAX_LENGTH = 60;

    // Idempotency key prefix
    public static final String REDEMPTION_IDEMPOTENCY_PREFIX = "RDEM-";

    // Segmentation thresholds (business-configurable; documented here)
    public static final int NEW_CUSTOMER_ORDER_THRESHOLD = 1;
    public static final int REPEAT_CUSTOMER_ORDER_THRESHOLD = 2;
    public static final int HIGH_VALUE_ORDER_THRESHOLD = 3;

    // Inactive: no order in last N days
    public static final int INACTIVE_DAYS_THRESHOLD = 90;

    // Pagination
    public static final int DEFAULT_PAGE_SIZE = 20;
}
