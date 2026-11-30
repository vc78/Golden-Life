package com.goldenlife.backend.modules.analytics.constants;

import java.math.RoundingMode;
import java.time.ZoneId;

/**
 * Shared constants, permissions, roles, timezone, and rounding rules for Analytics & BI.
 */
public final class AnalyticsConstants {

    private AnalyticsConstants() {
    }

    public static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");
    public static final int MONETARY_SCALE = 2;
    public static final int KPI_SCALE = 4;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    public static final String PERMISSION_REPORT_VIEW = "REPORT_VIEW";
    public static final String PERMISSION_REPORT_EXPORT = "REPORT_EXPORT";
    public static final String PERMISSION_FINANCE_VIEW = "FINANCE_VIEW";
    public static final String PERMISSION_FINANCE_MANAGE = "FINANCE_MANAGE";

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_FINANCE_ADMIN = "FINANCE_ADMIN";
    public static final String ROLE_AUDITOR = "AUDITOR";
    public static final String ROLE_ORDER_MANAGER = "ORDER_MANAGER";
    public static final String ROLE_INVENTORY_MANAGER = "INVENTORY_MANAGER";
    public static final String ROLE_PROCUREMENT_MANAGER = "PROCUREMENT_MANAGER";
    public static final String ROLE_DELIVERY_MANAGER = "DELIVERY_MANAGER";
    public static final String ROLE_MARKETING_MANAGER = "MARKETING_MANAGER";
    public static final String ROLE_SERVICE_COORDINATOR = "SERVICE_COORDINATOR";

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final int DEFAULT_TOP_LIMIT = 10;
    public static final String EXECUTION_REF_PREFIX = "RPT-";
}
