package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryZone;
import com.goldenlife.backend.modules.delivery.enums.DeliveryZoneStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryZoneRepository extends JpaRepository<DeliveryZone, Long> {
    Optional<DeliveryZone> findByZoneCode(String zoneCode);
    Page<DeliveryZone> findByDeliveryZoneStatus(DeliveryZoneStatus status, Pageable pageable);
}
