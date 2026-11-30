package com.goldenlife.backend.modules.inventory.integration;

import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.membership.integration.MembershipInventoryPort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Provides stock availability checks for customer-selected FMCG membership kit items.
 */
@Component
public class MembershipInventoryAdapter implements MembershipInventoryPort {

    private final InventoryStockService inventoryStockService;

    public MembershipInventoryAdapter(InventoryStockService inventoryStockService) {
        this.inventoryStockService = inventoryStockService;
    }

    @Override
    public boolean isStockAvailableForKit(Long variantId, BigDecimal quantity) {
        return inventoryStockService.isVariantAvailable(variantId, quantity);
    }
}
