package com.goldenlife.backend.common.constants;

/**
 * Centralized application-wide constants for headers, MDC keys, pagination defaults, and locale settings.
 * Module-specific business constants belong inside their respective business modules.
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    // HTTP Headers
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    // MDC Logging Keys
    public static final String MDC_CORRELATION_ID = "correlationId";

    // Pagination Defaults
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_DIRECTION = "DESC";

    // Locale / Timezone / Currency
    public static final String DEFAULT_TIMEZONE = "Asia/Kolkata";
    public static final String DEFAULT_CURRENCY_CODE = "INR";

    // Auditing
    public static final String SYSTEM_AUDITOR = "SYSTEM";
}
