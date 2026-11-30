package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderShipment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderShipmentRepository extends JpaRepository<OrderShipment, Long> {

    @EntityGraph(attributePaths = {"dispatchedBy"})
    List<OrderShipment> findByOrder_OrderIdOrderByShipmentIdDesc(Long orderId);

    Optional<OrderShipment> findByShipmentIdAndOrder_OrderId(Long shipmentId, Long orderId);

    Optional<OrderShipment> findByShipmentReferenceIgnoreCase(String shipmentReference);
}
