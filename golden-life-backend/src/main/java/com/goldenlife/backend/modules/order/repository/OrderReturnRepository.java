package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderReturn;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderReturnRepository extends JpaRepository<OrderReturn, Long> {

    @EntityGraph(attributePaths = {"requestedBy", "reviewedBy"})
    List<OrderReturn> findByOrder_OrderIdOrderByReturnIdDesc(Long orderId);

    @EntityGraph(attributePaths = {"requestedBy", "reviewedBy", "order"})
    Optional<OrderReturn> findByReturnIdAndOrder_OrderId(Long returnId, Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM OrderReturn r JOIN FETCH r.order o WHERE r.returnId = :returnId AND o.orderId = :orderId")
    Optional<OrderReturn> findWithLockByReturnIdAndOrderId(@Param("returnId") Long returnId, @Param("orderId") Long orderId);
}
