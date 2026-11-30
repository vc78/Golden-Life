package com.goldenlife.backend.modules.order.integration;

import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.security.authorization.ResourceOwnershipChecker;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integrates Order ownership verification into Security's centralized ResourceOwnershipService.
 */
@Component
public class OrderOwnershipChecker implements ResourceOwnershipChecker {

    private final OrderEntityRepository orderRepository;

    public OrderOwnershipChecker(OrderEntityRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.ORDER;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return orderRepository.findWithUserByOrderId(resourceId)
                .map(order -> order.getUser() != null && userId.equals(order.getUser().getUserId()))
                .orElse(false);
    }
}
