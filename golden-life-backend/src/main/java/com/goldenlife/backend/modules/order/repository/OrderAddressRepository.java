package com.goldenlife.backend.modules.order.repository;

import com.goldenlife.backend.modules.order.entity.OrderAddress;
import com.goldenlife.backend.modules.order.enums.OrderAddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderAddressRepository extends JpaRepository<OrderAddress, Long> {

    List<OrderAddress> findByOrder_OrderIdOrderByOrderAddressIdAsc(Long orderId);

    Optional<OrderAddress> findByOrder_OrderIdAndAddressType(Long orderId, OrderAddressType addressType);
}
