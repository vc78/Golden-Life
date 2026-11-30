package com.goldenlife.backend.modules.order.lifecycle;

import com.goldenlife.backend.modules.order.constants.OrderConstants;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.exception.InvalidOrderStatusTransitionException;
import com.goldenlife.backend.modules.order.exception.OrderCancellationNotAllowedException;
import com.goldenlife.backend.modules.order.exception.ReturnNotAllowedException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enforces legal OrderStatus transitions matching the MySQL enum schema.
 */
@Component
public class OrderLifecycleValidator {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);
    private static final Set<OrderStatus> CANCELLABLE_STATUSES = EnumSet.of(
            OrderStatus.DRAFT,
            OrderStatus.PENDING_CONFIRMATION,
            OrderStatus.CONFIRMED,
            OrderStatus.PROCESSING
    );

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.DRAFT, EnumSet.of(OrderStatus.PENDING_CONFIRMATION, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PENDING_CONFIRMATION, EnumSet.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.CONFIRMED, EnumSet.of(OrderStatus.PROCESSING, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PROCESSING, EnumSet.of(OrderStatus.PARTIALLY_SHIPPED, OrderStatus.SHIPPED, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.PARTIALLY_SHIPPED, EnumSet.of(OrderStatus.SHIPPED, OrderStatus.DELIVERED, OrderStatus.CANCELLED));
        ALLOWED_TRANSITIONS.put(OrderStatus.SHIPPED, EnumSet.of(OrderStatus.DELIVERED, OrderStatus.RETURNED));
        ALLOWED_TRANSITIONS.put(OrderStatus.DELIVERED, EnumSet.of(OrderStatus.RETURNED, OrderStatus.CLOSED));
        ALLOWED_TRANSITIONS.put(OrderStatus.CANCELLED, EnumSet.of(OrderStatus.CLOSED));
        ALLOWED_TRANSITIONS.put(OrderStatus.RETURNED, EnumSet.of(OrderStatus.CLOSED));
        ALLOWED_TRANSITIONS.put(OrderStatus.CLOSED, EnumSet.noneOf(OrderStatus.class));
    }

    public void validateTransition(OrderStatus current, OrderStatus target) {
        if (current == null || target == null) {
            throw new InvalidOrderStatusTransitionException("Order status values cannot be null");
        }
        if (current == target) {
            throw new InvalidOrderStatusTransitionException("Order is already in status " + target);
        }
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(OrderStatus.class));
        if (!allowed.contains(target)) {
            throw new InvalidOrderStatusTransitionException(
                    "Invalid order status transition from " + current + " to " + target
            );
        }
    }

    public void validateCustomerCancellationEligibility(OrderEntity order) {
        if (!CANCELLABLE_STATUSES.contains(order.getOrderStatus())) {
            throw new OrderCancellationNotAllowedException(
                    "Order in status " + order.getOrderStatus() + " cannot be cancelled"
            );
        }
    }

    public void validateAdminCancellationEligibility(OrderEntity order) {
        if (order.getOrderStatus() == OrderStatus.DELIVERED
                || order.getOrderStatus() == OrderStatus.CANCELLED
                || order.getOrderStatus() == OrderStatus.RETURNED
                || order.getOrderStatus() == OrderStatus.CLOSED) {
            throw new OrderCancellationNotAllowedException(
                    "Order in status " + order.getOrderStatus() + " cannot be cancelled"
            );
        }
    }

    public void validateReturnEligibility(OrderEntity order, LocalDateTime now) {
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new ReturnNotAllowedException("Returns are allowed only for delivered orders");
        }
        LocalDateTime deliveredAt = order.getDeliveredAt();
        if (deliveredAt != null && now.isAfter(deliveredAt.plusDays(OrderConstants.DEFAULT_RETURN_WINDOW_DAYS))) {
            throw new ReturnNotAllowedException(
                    "Return window of " + OrderConstants.DEFAULT_RETURN_WINDOW_DAYS + " days has expired"
            );
        }
    }
}
