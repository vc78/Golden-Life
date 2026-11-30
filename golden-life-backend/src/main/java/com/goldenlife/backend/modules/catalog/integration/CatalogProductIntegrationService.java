package com.goldenlife.backend.modules.catalog.integration;

import java.util.Optional;

/**
 * Cross-module contract consumed by Cart, Order, and Membership modules
 * to obtain authoritative server-side product pricing and variant metadata.
 */
public interface CatalogProductIntegrationService {

    Optional<CatalogVariantSnapshot> getPurchasableVariantSnapshot(Long variantId, long quantity);

    Optional<CatalogVariantSnapshot> getPurchasableVariantBySku(String sku, long quantity);
}
