package com.goldenlife.backend.modules.delivery.repository;

import com.goldenlife.backend.modules.delivery.entity.DeliveryProof;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryProofRepository extends JpaRepository<DeliveryProof, Long> {
    List<DeliveryProof> findByDeliveryAssignment_DeliveryAssignmentIdOrderByCapturedAtDesc(Long assignmentId);
}
