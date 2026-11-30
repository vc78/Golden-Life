package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderCancellation;
import com.goldenlife.backend.modules.order.enums.CancellationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderCancellationRepository extends JpaRepository<OrderCancellation, Long> {

    @EntityGraph(attributePaths = {"requestedBy", "approvedBy"})
    List<OrderCancellation> findByOrder_OrderIdOrderByCancellationIdDesc(Long orderId);

    Optional<OrderCancellation> findByCancellationIdAndOrder_OrderId(Long cancellationId, Long orderId);

    boolean existsByOrder_OrderIdAndCancellationStatusIn(Long orderId, Collection<CancellationStatus> statuses);
}
