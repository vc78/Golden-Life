package com.goldenlife.backend.modules.delivery.service.impl;

import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.integration.event.definition.DeliveryCompletedEvent;
import com.goldenlife.backend.integration.event.publisher.IntegrationEventPublisher;
import com.goldenlife.backend.modules.delivery.dto.*;
import com.goldenlife.backend.modules.delivery.entity.*;
import com.goldenlife.backend.modules.delivery.enums.*;
import com.goldenlife.backend.modules.delivery.exception.*;
import com.goldenlife.backend.modules.delivery.repository.*;
import com.goldenlife.backend.modules.delivery.service.DeliveryService;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryPartnerRepository partnerRepository;
    private final DeliveryExecutiveRepository executiveRepository;
    private final DeliveryAssignmentRepository assignmentRepository;
    private final DeliveryStatusHistoryRepository statusHistoryRepository;
    private final DeliveryTrackingEventRepository trackingEventRepository;
    private final DeliveryProofRepository proofRepository;
    private final OrderEntityRepository orderRepository;
    private final UserRepository userRepository;
    private final IntegrationEventPublisher eventPublisher;

    public DeliveryServiceImpl(
            DeliveryPartnerRepository partnerRepository,
            DeliveryExecutiveRepository executiveRepository,
            DeliveryAssignmentRepository assignmentRepository,
            DeliveryStatusHistoryRepository statusHistoryRepository,
            DeliveryTrackingEventRepository trackingEventRepository,
            DeliveryProofRepository proofRepository,
            OrderEntityRepository orderRepository,
            UserRepository userRepository,
            IntegrationEventPublisher eventPublisher
    ) {
        this.partnerRepository = partnerRepository;
        this.executiveRepository = executiveRepository;
        this.assignmentRepository = assignmentRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.trackingEventRepository = trackingEventRepository;
        this.proofRepository = proofRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public DeliveryPartnerResponse createPartner(DeliveryPartnerRequest request) {
        String code = request.partnerCode().trim().toUpperCase();
        if (partnerRepository.findByPartnerCode(code).isPresent()) {
            throw new DuplicateResourceException("Delivery partner code already exists: " + code);
        }
        DeliveryPartner partner = new DeliveryPartner();
        partner.setPartnerCode(code);
        partner.setPartnerName(request.partnerName().trim());
        partner.setPartnerType(request.partnerType());
        partner.setPartnerStatus(DeliveryPartnerStatus.ACTIVE);
        partner.setContactPerson(request.contactPerson());
        partner.setContactPhone(request.contactPhone());
        partner.setContactEmail(request.contactEmail());
        DeliveryPartner saved = partnerRepository.save(partner);
        return toPartnerResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DeliveryPartnerResponse> listPartners(Pageable pageable) {
        return partnerRepository.findAll(pageable).map(this::toPartnerResponse);
    }

    @Override
    @Transactional
    public DeliveryAssignmentResponse assignDelivery(AssignDeliveryRequest request, Long actorUserId) {
        OrderEntity order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new DeliveryOperationException("Order not found: " + request.orderId()));
        DeliveryPartner partner = partnerRepository.findById(request.deliveryPartnerId())
                .orElseThrow(() -> new DeliveryPartnerNotFoundException("Delivery partner not found: " + request.deliveryPartnerId()));
        DeliveryExecutive executive = executiveRepository.findById(request.deliveryExecutiveId())
                .orElseThrow(() -> new DeliveryExecutiveNotFoundException("Delivery executive not found: " + request.deliveryExecutiveId()));
        User actor = actorUserId != null ? userRepository.findById(actorUserId).orElse(null) : null;

        LocalDateTime now = LocalDateTime.now();
        DeliveryAssignment assignment = new DeliveryAssignment();
        assignment.setAssignmentNumber("DLV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        assignment.setOrder(order);
        assignment.setDeliveryPartner(partner);
        assignment.setDeliveryExecutive(executive);
        assignment.setAssignmentStatus(AssignmentStatus.ASSIGNED);
        assignment.setAssignedAt(now);
        assignment.setExpectedDeliveryAt(request.expectedDeliveryAt());
        assignment.setDeliveryNotes(request.deliveryNotes());
        assignment.setAssignedBy(actor);
        DeliveryAssignment saved = assignmentRepository.save(assignment);

        recordHistory(saved, null, AssignmentStatus.ASSIGNED, actor, null, "Initial delivery assignment");
        recordEventInternal(saved, TrackingEventType.ASSIGNMENT_CREATED, "Delivery assigned", null, null, null, TrackingEventSource.ADMIN, actor);
        return toAssignmentResponse(saved);
    }

    @Override
    @Transactional
    public DeliveryAssignmentResponse updateStatus(Long assignmentId, UpdateDeliveryStatusRequest request, Long actorUserId) {
        DeliveryAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new DeliveryAssignmentNotFoundException("Delivery assignment not found: " + assignmentId));
        User actor = actorUserId != null ? userRepository.findById(actorUserId).orElse(null) : null;

        AssignmentStatus previous = assignment.getAssignmentStatus();
        AssignmentStatus target = request.targetStatus();
        if (previous == AssignmentStatus.DELIVERED || previous == AssignmentStatus.CANCELLED) {
            throw new InvalidDeliveryTransitionException("Cannot transition delivery from terminal status: " + previous);
        }

        LocalDateTime now = LocalDateTime.now();
        assignment.setAssignmentStatus(target);
        if (target == AssignmentStatus.ACCEPTED && assignment.getAcceptedAt() == null) {
            assignment.setAcceptedAt(now);
        } else if (target == AssignmentStatus.PICKED_UP && assignment.getPickedUpAt() == null) {
            assignment.setPickedUpAt(now);
        } else if (target == AssignmentStatus.DELIVERED) {
            assignment.setDeliveredAt(now);
        }

        DeliveryAssignment saved = assignmentRepository.save(assignment);
        recordHistory(saved, previous, target, actor, request.locationDescription(), request.changeReason());

        TrackingEventType eventType = switch (target) {
            case PICKED_UP -> TrackingEventType.PICKED_UP;
            case IN_TRANSIT -> TrackingEventType.IN_TRANSIT;
            case OUT_FOR_DELIVERY -> TrackingEventType.OUT_FOR_DELIVERY;
            case DELIVERED -> TrackingEventType.DELIVERED;
            case FAILED -> TrackingEventType.DELIVERY_FAILED;
            default -> TrackingEventType.OTHER;
        };
        recordEventInternal(saved, eventType, request.changeReason(), request.locationDescription(), null, null, TrackingEventSource.ADMIN, actor);

        if (target == AssignmentStatus.DELIVERED) {
            eventPublisher.publish(new DeliveryCompletedEvent(
                    UUID.randomUUID().toString(),
                    "DeliveryCompleted",
                    "delivery",
                    "DELIVERY_ASSIGNMENT",
                    saved.getDeliveryAssignmentId().toString(),
                    Instant.now(),
                    "1.0",
                    "delivery-completed:" + saved.getDeliveryAssignmentId(),
                    null,
                    saved.getOrder().getOrderId()
            ));
        }

        return toAssignmentResponse(saved);
    }

    @Override
    @Transactional
    public TrackingEventResponse recordTrackingEvent(Long assignmentId, RecordTrackingEventRequest request, Long actorUserId) {
        DeliveryAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new DeliveryAssignmentNotFoundException("Delivery assignment not found: " + assignmentId));
        User actor = actorUserId != null ? userRepository.findById(actorUserId).orElse(null) : null;
        TrackingEventSource source = request.eventSource() != null ? request.eventSource() : TrackingEventSource.DELIVERY_EXECUTIVE;
        DeliveryTrackingEvent event = recordEventInternal(
                assignment,
                request.eventType(),
                request.eventDescription(),
                request.locationDescription(),
                request.latitude(),
                request.longitude(),
                source,
                actor
        );
        return toTrackingResponse(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingEventResponse> getTrackingEvents(Long assignmentId) {
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new DeliveryAssignmentNotFoundException("Delivery assignment not found: " + assignmentId);
        }
        return trackingEventRepository.findByDeliveryAssignment_DeliveryAssignmentIdOrderByEventTimeAsc(assignmentId)
                .stream()
                .map(this::toTrackingResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeliveryProofResponse submitProof(Long assignmentId, SubmitDeliveryProofRequest request, Long actorUserId) {
        DeliveryAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new DeliveryAssignmentNotFoundException("Delivery assignment not found: " + assignmentId));
        User actor = actorUserId != null ? userRepository.findById(actorUserId).orElse(null) : null;

        DeliveryProof proof = new DeliveryProof();
        proof.setDeliveryAssignment(assignment);
        proof.setProofType(request.proofType());
        proof.setProofReference(request.proofReference());
        proof.setStorageUrl(request.storageUrl());
        proof.setVerificationStatus(ProofVerificationStatus.VERIFIED);
        proof.setVerifiedBy(actor);
        LocalDateTime now = LocalDateTime.now();
        proof.setCapturedAt(now);
        proof.setVerifiedAt(now);
        proof.setVerificationNotes(request.verificationNotes());
        DeliveryProof saved = proofRepository.save(proof);
        return new DeliveryProofResponse(
                saved.getDeliveryProofId(),
                assignment.getDeliveryAssignmentId(),
                saved.getProofType(),
                saved.getProofReference(),
                saved.getStorageUrl(),
                saved.getVerificationStatus(),
                saved.getCapturedAt(),
                saved.getVerifiedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryAssignmentResponse getAssignmentByOrder(Long orderId) {
        DeliveryAssignment assignment = assignmentRepository.findTopByOrder_OrderIdOrderByAssignedAtDesc(orderId)
                .orElseThrow(() -> new DeliveryAssignmentNotFoundException("No delivery assignment found for order: " + orderId));
        return toAssignmentResponse(assignment);
    }

    private void recordHistory(
            DeliveryAssignment assignment,
            AssignmentStatus previous,
            AssignmentStatus target,
            User actor,
            String location,
            String reason
    ) {
        DeliveryStatusHistory history = new DeliveryStatusHistory();
        history.setDeliveryAssignment(assignment);
        history.setPreviousStatus(previous);
        history.setNewStatus(target);
        history.setChangedBy(actor);
        history.setLocationDescription(location);
        history.setChangeReason(reason);
        statusHistoryRepository.save(history);
    }

    private DeliveryTrackingEvent recordEventInternal(
            DeliveryAssignment assignment,
            TrackingEventType eventType,
            String description,
            String location,
            java.math.BigDecimal lat,
            java.math.BigDecimal lng,
            TrackingEventSource source,
            User actor
    ) {
        DeliveryTrackingEvent event = new DeliveryTrackingEvent();
        event.setDeliveryAssignment(assignment);
        event.setEventType(eventType);
        event.setEventDescription(description);
        event.setLocationDescription(location);
        event.setLatitude(lat);
        event.setLongitude(lng);
        event.setEventSource(source);
        event.setRecordedBy(actor);
        event.setEventTime(LocalDateTime.now());
        return trackingEventRepository.save(event);
    }

    private DeliveryPartnerResponse toPartnerResponse(DeliveryPartner p) {
        return new DeliveryPartnerResponse(
                p.getDeliveryPartnerId(),
                p.getPartnerCode(),
                p.getPartnerName(),
                p.getPartnerType(),
                p.getPartnerStatus(),
                p.getContactPerson(),
                p.getContactPhone(),
                p.getContactEmail()
        );
    }

    private DeliveryAssignmentResponse toAssignmentResponse(DeliveryAssignment a) {
        return new DeliveryAssignmentResponse(
                a.getDeliveryAssignmentId(),
                a.getAssignmentNumber(),
                a.getOrder().getOrderId(),
                a.getDeliveryPartner().getDeliveryPartnerId(),
                a.getDeliveryExecutive().getDeliveryExecutiveId(),
                a.getAssignmentStatus(),
                a.getAssignedAt(),
                a.getAcceptedAt(),
                a.getPickedUpAt(),
                a.getDeliveredAt(),
                a.getExpectedDeliveryAt(),
                a.getDeliveryNotes()
        );
    }

    private TrackingEventResponse toTrackingResponse(DeliveryTrackingEvent e) {
        return new TrackingEventResponse(
                e.getTrackingEventId(),
                e.getDeliveryAssignment().getDeliveryAssignmentId(),
                e.getEventType(),
                e.getEventDescription(),
                e.getLocationDescription(),
                e.getLatitude(),
                e.getLongitude(),
                e.getEventSource(),
                e.getEventTime()
        );
    }
}
