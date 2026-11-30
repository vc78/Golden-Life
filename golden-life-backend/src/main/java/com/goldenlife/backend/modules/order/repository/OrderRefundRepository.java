package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderRefund;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRefundRepository extends JpaRepository<OrderRefund, Long> {

    @EntityGraph(attributePaths = {"orderReturn", "orderCancellation", "initiatedBy", "approvedBy"})
    List<OrderRefund> findByOrder_OrderIdOrderByRefundIdDesc(Long orderId);

    Optional<OrderRefund> findByOrderCancellation_CancellationId(Long cancellationId);

    Optional<OrderRefund> findByOrderReturn_ReturnId(Long returnId);

    Optional<OrderRefund> findByRefundReferenceIgnoreCase(String refundReference);
}
