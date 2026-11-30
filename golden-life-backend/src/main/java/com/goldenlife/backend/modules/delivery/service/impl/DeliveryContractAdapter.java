package com.goldenlife.backend.modules.delivery.service.impl;

import com.goldenlife.backend.integration.contract.delivery.DeliveryContract;
import com.goldenlife.backend.modules.delivery.dto.AssignDeliveryRequest;
import com.goldenlife.backend.modules.delivery.dto.DeliveryAssignmentResponse;
import com.goldenlife.backend.modules.delivery.entity.DeliveryAssignment;
import com.goldenlife.backend.modules.delivery.entity.DeliveryExecutive;
import com.goldenlife.backend.modules.delivery.entity.DeliveryPartner;
import com.goldenlife.backend.modules.delivery.enums.AvailabilityStatus;
import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerStatus;
import com.goldenlife.backend.modules.delivery.enums.EmploymentStatus;
import com.goldenlife.backend.modules.delivery.repository.DeliveryAssignmentRepository;
import com.goldenlife.backend.modules.delivery.repository.DeliveryExecutiveRepository;
import com.goldenlife.backend.modules.delivery.repository.DeliveryPartnerRepository;
import com.goldenlife.backend.modules.delivery.service.DeliveryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DeliveryContractAdapter implements DeliveryContract {

    private final DeliveryAssignmentRepository assignmentRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryExecutiveRepository executiveRepository;
    private final DeliveryService deliveryService;

    public DeliveryContractAdapter(
            DeliveryAssignmentRepository assignmentRepository,
            DeliveryPartnerRepository partnerRepository,
            DeliveryExecutiveRepository executiveRepository,
            DeliveryService deliveryService
    ) {
        this.assignmentRepository = assignmentRepository;
        this.partnerRepository = partnerRepository;
        this.executiveRepository = executiveRepository;
        this.deliveryService = deliveryService;
    }

    @Override
    @Transactional
    public DeliveryResult create(DeliveryCreateRequest request) {
        Optional<DeliveryAssignment> existing = assignmentRepository
                .findTopByOrder_OrderIdOrderByAssignedAtDesc(request.orderId());
        if (existing.isPresent()) {
            return new DeliveryResult(
                    true,
                    existing.get().getDeliveryAssignmentId(),
                    existing.get().getAssignmentStatus().name()
            );
        }

        Optional<DeliveryPartner> partnerOpt = partnerRepository
                .findFirstByPartnerStatusOrderByDeliveryPartnerIdAsc(DeliveryPartnerStatus.ACTIVE);
        Optional<DeliveryExecutive> execOpt = executiveRepository
                .findFirstByAvailabilityStatusAndEmploymentStatusOrderByDeliveryExecutiveIdAsc(
                        AvailabilityStatus.AVAILABLE, EmploymentStatus.ACTIVE);

        if (partnerOpt.isEmpty() || execOpt.isEmpty()) {
            return new DeliveryResult(false, null, "NO_AVAILABLE_DELIVERY_CAPACITY");
        }

        DeliveryAssignmentResponse assigned = deliveryService.assignDelivery(
                new AssignDeliveryRequest(
                        request.orderId(),
                        partnerOpt.get().getDeliveryPartnerId(),
                        execOpt.get().getDeliveryExecutiveId(),
                        LocalDateTime.now().plusDays(2),
                        "Auto-assigned for shipment " + request.shipmentId()
                ),
                null
        );
        return new DeliveryResult(true, assigned.deliveryAssignmentId(), assigned.assignmentStatus().name());
    }
}
