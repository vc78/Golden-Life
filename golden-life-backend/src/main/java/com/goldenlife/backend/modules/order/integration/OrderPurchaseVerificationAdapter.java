package com.goldenlife.backend.modules.order.integration;

import com.goldenlife.backend.modules.catalog.integration.OrderPurchaseVerificationPort;
import com.goldenlife.backend.modules.order.repository.OrderItemRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Satisfies Catalog's optional review verification port using persisted Order records.
 */
@Component
public class OrderPurchaseVerificationAdapter implements OrderPurchaseVerificationPort {

    private final OrderItemRepository orderItemRepository;

    public OrderPurchaseVerificationAdapter(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasCustomerPurchasedProduct(Long userId, Long productId) {
        if (userId == null || productId == null) {
            return false;
        }
        return orderItemRepository.hasCustomerPurchasedProduct(userId, productId);
    }
}
