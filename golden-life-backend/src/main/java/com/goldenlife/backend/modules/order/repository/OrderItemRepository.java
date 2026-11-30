package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT i FROM OrderItem i JOIN FETCH i.variant WHERE i.order.orderId = :orderId ORDER BY i.orderItemId ASC")
    List<OrderItem> findByOrderIdWithVariant(@Param("orderId") Long orderId);

    Optional<OrderItem> findByOrderItemIdAndOrder_OrderId(Long orderItemId, Long orderId);

    @Query("""
            SELECT COUNT(i) > 0
            FROM OrderItem i
            JOIN i.variant v
            JOIN i.order o
            WHERE o.user.userId = :userId
              AND v.product.productId = :productId
              AND o.orderStatus IN ('CONFIRMED', 'PROCESSING', 'PARTIALLY_SHIPPED', 'SHIPPED', 'DELIVERED', 'CLOSED')
            """)
    boolean hasCustomerPurchasedProduct(@Param("userId") Long userId, @Param("productId") Long productId);
}
