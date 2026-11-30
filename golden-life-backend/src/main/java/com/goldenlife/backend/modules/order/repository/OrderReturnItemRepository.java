package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderReturnItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface OrderReturnItemRepository extends JpaRepository<OrderReturnItem, Long> {

    @EntityGraph(attributePaths = {"orderItem", "variant"})
    List<OrderReturnItem> findByOrderReturn_ReturnIdOrderByReturnItemIdAsc(Long returnId);

    @EntityGraph(attributePaths = {"orderItem", "variant"})
    List<OrderReturnItem> findByOrderReturn_ReturnIdIn(List<Long> returnIds);

    @Query("""
            SELECT COALESCE(SUM(ri.requestedQuantity), 0)
            FROM OrderReturnItem ri
            JOIN ri.orderReturn r
            WHERE ri.orderItem.orderItemId = :orderItemId
              AND r.returnStatus NOT IN ('REJECTED', 'CANCELLED')
            """)
    BigDecimal sumCommittedReturnQuantityByOrderItemId(@Param("orderItemId") Long orderItemId);
}
