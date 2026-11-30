package com.goldenlife.backend.modules.procurement.constants;

/**
 * Shared constants, role names, permission keys, and reference prefixes for Procurement.
 */
public final class ProcurementConstants {

    private ProcurementConstants() {
    }

    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ROLE_PROCUREMENT_MANAGER = "PROCUREMENT_MANAGER";
    public static final String ROLE_FINANCE_ADMIN = "FINANCE_ADMIN";
    public static final String ROLE_INVENTORY_MANAGER = "INVENTORY_MANAGER";
    public static final String ROLE_AUDITOR = "AUDITOR";

    public static final String PERMISSION_INVENTORY_UPDATE = "INVENTORY_UPDATE";
    public static final String PERMISSION_FINANCE_VIEW = "FINANCE_VIEW";
    public static final String PERMISSION_FINANCE_MANAGE = "FINANCE_MANAGE";
    public static final String PERMISSION_REPORT_VIEW = "REPORT_VIEW";

    public static final String DEFAULT_CURRENCY = "INR";
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String PO_NUMBER_PREFIX = "PO-";
    public static final String GRN_NUMBER_PREFIX = "GRN-";
    public static final String SUPPLIER_PAYMENT_REF_PREFIX = "SPAY-";
}
