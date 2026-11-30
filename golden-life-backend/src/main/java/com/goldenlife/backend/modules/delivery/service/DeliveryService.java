package com.goldenlife.backend.modules.delivery.service;

import com.goldenlife.backend.modules.delivery.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeliveryService {

    DeliveryPartnerResponse createPartner(DeliveryPartnerRequest request);

    Page<DeliveryPartnerResponse> listPartners(Pageable pageable);

    DeliveryAssignmentResponse assignDelivery(AssignDeliveryRequest request, Long actorUserId);

    DeliveryAssignmentResponse updateStatus(Long assignmentId, UpdateDeliveryStatusRequest request, Long actorUserId);

    TrackingEventResponse recordTrackingEvent(Long assignmentId, RecordTrackingEventRequest request, Long actorUserId);

    List<TrackingEventResponse> getTrackingEvents(Long assignmentId);

    DeliveryProofResponse submitProof(Long assignmentId, SubmitDeliveryProofRequest request, Long actorUserId);

    DeliveryAssignmentResponse getAssignmentByOrder(Long orderId);
}
