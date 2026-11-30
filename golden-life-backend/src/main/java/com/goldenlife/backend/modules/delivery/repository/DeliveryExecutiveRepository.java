package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryExecutive;
import com.goldenlife.backend.modules.delivery.enums.AvailabilityStatus;
import com.goldenlife.backend.modules.delivery.enums.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryExecutiveRepository extends JpaRepository<DeliveryExecutive, Long> {
    Optional<DeliveryExecutive> findFirstByAvailabilityStatusAndEmploymentStatusOrderByDeliveryExecutiveIdAsc(
            AvailabilityStatus availabilityStatus, EmploymentStatus employmentStatus);
    Page<DeliveryExecutive> findByDeliveryPartner_DeliveryPartnerId(Long partnerId, Pageable pageable);
}
