package com.goldenlife.backend.modules.order.integration;

import java.math.BigDecimal;

/**
 * Integration contract with the Marketing module for promo-code/order-level discount calculation.
 */
public interface OrderPromotionPort {

    BigDecimal calculatePromoDiscount(Long userId, String couponCode, BigDecimal subtotal);
}
