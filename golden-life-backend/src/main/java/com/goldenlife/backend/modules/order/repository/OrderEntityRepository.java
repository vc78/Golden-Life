package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderEntityRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {

    @EntityGraph(attributePaths = {"user"})
    Optional<OrderEntity> findWithUserByOrderId(Long orderId);

    @EntityGraph(attributePaths = {"user"})
    Optional<OrderEntity> findByOrderNumberIgnoreCase(String orderNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderEntity o JOIN FETCH o.user WHERE o.orderId = :orderId")
    Optional<OrderEntity> findWithLockByOrderId(@Param("orderId") Long orderId);

    Page<OrderEntity> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<OrderEntity> findByUser_UserIdAndOrderStatusOrderByCreatedAtDesc(Long userId, OrderStatus orderStatus, Pageable pageable);

    boolean existsByOrderNumberIgnoreCase(String orderNumber);
}
