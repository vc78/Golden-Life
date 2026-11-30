package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryPartner;
import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    Optional<DeliveryPartner> findByPartnerCode(String partnerCode);
    Optional<DeliveryPartner> findFirstByPartnerStatusOrderByDeliveryPartnerIdAsc(DeliveryPartnerStatus status);
    Page<DeliveryPartner> findByPartnerStatus(DeliveryPartnerStatus status, Pageable pageable);
}
