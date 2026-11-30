package com.goldenlife.backend.modules.inventory.constants;

import java.math.BigDecimal;

/**
 * Shared constants, permissions, defaults, and reference prefixes for the Inventory module.
 */
public final class InventoryConstants {

    private InventoryConstants() {
    }

    public static final String PERMISSION_INVENTORY_VIEW = "INVENTORY_VIEW";
    public static final String PERMISSION_INVENTORY_UPDATE = "INVENTORY_UPDATE";
    public static final String PERMISSION_INVENTORY_ADJUST = "INVENTORY_ADJUST";

    public static final BigDecimal ZERO_QTY = new BigDecimal("0.000");
    public static final BigDecimal DEFAULT_LOW_STOCK_THRESHOLD = new BigDecimal("10.000");

    public static final int DEFAULT_EXPIRY_WARNING_DAYS = 30;
    public static final int DEFAULT_RESERVATION_TTL_MINUTES = 30;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final String TXN_REF_PREFIX = "TXN-";
    public static final String RES_REF_PREFIX = "RES-";
    public static final String ADJ_REF_PREFIX = "ADJ-";
    public static final String ALT_REF_PREFIX = "ALT-";
    public static final String TRF_REF_PREFIX = "TRF-";

    public static final String REF_TYPE_GOODS_RECEIPT = "GOODS_RECEIPT";
    public static final String REF_TYPE_GOODS_RECEIPT_ITEM = "GOODS_RECEIPT_ITEM";
    public static final String REF_TYPE_ORDER = "ORDER";
    public static final String REF_TYPE_RESERVATION = "INVENTORY_RESERVATION";
    public static final String REF_TYPE_ADJUSTMENT = "INVENTORY_ADJUSTMENT";
    public static final String REF_TYPE_STOCK_TRANSFER = "STOCK_TRANSFER";
    public static final String REF_TYPE_STOCK_ISSUE = "STOCK_ISSUE";
}
