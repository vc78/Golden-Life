package com.goldenlife.backend.modules.catalog.integration;

/**
 * SPI boundary for verifying whether a customer has a delivered/completed purchase
 * before marking a product review as a verified purchase.
 */
public interface OrderPurchaseVerificationPort {

    boolean hasCustomerPurchasedProduct(Long userId, Long productId);
}
