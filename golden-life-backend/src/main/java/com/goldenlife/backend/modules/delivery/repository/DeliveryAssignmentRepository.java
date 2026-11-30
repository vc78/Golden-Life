package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryAssignment;
import com.goldenlife.backend.modules.delivery.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignment, Long> {
    Optional<DeliveryAssignment> findByAssignmentNumber(String assignmentNumber);
    Optional<DeliveryAssignment> findTopByOrder_OrderIdOrderByAssignedAtDesc(Long orderId);
    Page<DeliveryAssignment> findByAssignmentStatus(AssignmentStatus status, Pageable pageable);
    Page<DeliveryAssignment> findByDeliveryExecutive_DeliveryExecutiveId(Long executiveId, Pageable pageable);
}
