package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryTrackingEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryTrackingEventRepository extends JpaRepository<DeliveryTrackingEvent, Long> {
    List<DeliveryTrackingEvent> findByDeliveryAssignment_DeliveryAssignmentIdOrderByEventTimeAsc(Long assignmentId);
}
