package com.goldenlife.backend.modules.membership.integration;

import java.math.BigDecimal;

/**
 * Optional SPI for Inventory availability checks before adding FMCG kit items.
 */
public interface MembershipInventoryPort {

    boolean isStockAvailableForKit(Long variantId, BigDecimal quantity);
}
