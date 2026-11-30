package com.goldenlife.backend.modules.delivery.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.delivery.dto.*;
import com.goldenlife.backend.modules.delivery.service.DeliveryService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final AuthenticatedUserService authenticatedUserService;

    public DeliveryController(
            DeliveryService deliveryService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.deliveryService = deliveryService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/partners")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
    public ResponseEntity<ApiResponse<DeliveryPartnerResponse>> createPartner(
            @Valid @RequestBody DeliveryPartnerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Delivery partner created", deliveryService.createPartner(request)));
    }

    @GetMapping("/partners")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR','CUSTOMER_SUPPORT')")
    public ResponseEntity<ApiResponse<Page<DeliveryPartnerResponse>>> listPartners(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Delivery partners retrieved", deliveryService.listPartners(pageable)));
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
    public ResponseEntity<ApiResponse<DeliveryAssignmentResponse>> assignDelivery(
            @Valid @RequestBody AssignDeliveryRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Delivery assigned", deliveryService.assignDelivery(request, actorId)));
    }

    @PatchMapping("/assignments/{assignmentId:\\d+}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
    public ResponseEntity<ApiResponse<DeliveryAssignmentResponse>> updateStatus(
            @PathVariable Long assignmentId,
            @Valid @RequestBody UpdateDeliveryStatusRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Delivery status updated",
                deliveryService.updateStatus(assignmentId, request, actorId)
        ));
    }

    @PostMapping("/assignments/{assignmentId:\\d+}/tracking")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
    public ResponseEntity<ApiResponse<TrackingEventResponse>> recordTrackingEvent(
            @PathVariable Long assignmentId,
            @Valid @RequestBody RecordTrackingEventRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Tracking event recorded",
                        deliveryService.recordTrackingEvent(assignmentId, request, actorId)
                ));
    }

    @GetMapping("/assignments/{assignmentId:\\d+}/tracking")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<TrackingEventResponse>>> getTrackingEvents(
            @PathVariable Long assignmentId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Tracking events retrieved",
                deliveryService.getTrackingEvents(assignmentId)
        ));
    }

    @PostMapping("/assignments/{assignmentId:\\d+}/proof")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
    public ResponseEntity<ApiResponse<DeliveryProofResponse>> submitProof(
            @PathVariable Long assignmentId,
            @Valid @RequestBody SubmitDeliveryProofRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Delivery proof submitted", deliveryService.submitProof(assignmentId, request, actorId)));
    }

    @GetMapping("/orders/{orderId:\\d+}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DeliveryAssignmentResponse>> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Delivery assignment retrieved",
                deliveryService.getAssignmentByOrder(orderId)
        ));
    }
}
