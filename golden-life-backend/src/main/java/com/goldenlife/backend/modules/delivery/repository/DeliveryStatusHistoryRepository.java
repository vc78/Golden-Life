package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryStatusHistoryRepository extends JpaRepository<DeliveryStatusHistory, Long> {
    List<DeliveryStatusHistory> findByDeliveryAssignment_DeliveryAssignmentIdOrderByChangedAtAsc(Long assignmentId);
}
