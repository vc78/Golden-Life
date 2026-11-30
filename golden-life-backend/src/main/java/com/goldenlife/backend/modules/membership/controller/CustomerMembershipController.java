package com.goldenlife.backend.modules.membership.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.membership.dto.request.BenefitUsageRequest;
import com.goldenlife.backend.modules.membership.dto.request.InitiateMembershipPaymentRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipApplicationRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemQuantityRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitItemRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipKitRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipRenewalRequest;
import com.goldenlife.backend.modules.membership.dto.response.BenefitUsageResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipKitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPaymentResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipRenewalResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipStatusHistoryResponse;
import com.goldenlife.backend.modules.membership.service.MembershipApplicationService;
import com.goldenlife.backend.modules.membership.service.MembershipBenefitService;
import com.goldenlife.backend.modules.membership.service.MembershipKitService;
import com.goldenlife.backend.modules.membership.service.MembershipPlanService;
import com.goldenlife.backend.modules.membership.service.MembershipService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/memberships")
public class CustomerMembershipController {

    private final MembershipPlanService planService;
    private final MembershipApplicationService applicationService;
    private final MembershipKitService kitService;
    private final MembershipService membershipService;
    private final MembershipBenefitService benefitService;
    private final SecurityContextUserResolver userResolver;

    public CustomerMembershipController(
            MembershipPlanService planService,
            MembershipApplicationService applicationService,
            MembershipKitService kitService,
            MembershipService membershipService,
            MembershipBenefitService benefitService,
            SecurityContextUserResolver userResolver
    ) {
        this.planService = planService;
        this.applicationService = applicationService;
        this.kitService = kitService;
        this.membershipService = membershipService;
        this.benefitService = benefitService;
        this.userResolver = userResolver;
    }

    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<MembershipPlanResponse>>> getActivePlans() {
        return ResponseEntity.ok(ApiResponse.success(
                "Active membership plans retrieved successfully",
                planService.getActivePlans()
        ));
    }

    @GetMapping("/plans/{planId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getPlanDetails(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Membership plan retrieved successfully",
                planService.getActivePlan(planId)
        ));
    }

    @PostMapping("/applications")
    public ResponseEntity<ApiResponse<MembershipApplicationResponse>> submitApplication(
            @Valid @RequestBody MembershipApplicationRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        MembershipApplicationResponse created = applicationService.submitApplication(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership application submitted successfully", created));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<MembershipApplicationResponse>>> getMyApplications(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership applications retrieved successfully",
                applicationService.getCustomerApplications(currentUser.getUserId())
        ));
    }

    @GetMapping("/applications/{applicationId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipApplicationResponse>> getMyApplication(
            @PathVariable Long applicationId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership application retrieved successfully",
                applicationService.getCustomerApplication(currentUser.getUserId(), applicationId)
        ));
    }

    @PostMapping("/applications/{applicationId:\\d+}/kit")
    public ResponseEntity<ApiResponse<MembershipKitResponse>> createOrUpdateKit(
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) MembershipKitRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership kit initialized",
                kitService.createOrUpdateKit(currentUser.getUserId(), applicationId, request)
        ));
    }

    @GetMapping("/applications/{applicationId:\\d+}/kit")
    public ResponseEntity<ApiResponse<MembershipKitResponse>> getSelectedKit(
            @PathVariable Long applicationId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership kit retrieved successfully",
                kitService.getKitByApplication(currentUser.getUserId(), applicationId)
        ));
    }

    @PostMapping("/applications/{applicationId:\\d+}/kit/items")
    public ResponseEntity<ApiResponse<MembershipKitResponse>> addKitItem(
            @PathVariable Long applicationId,
            @Valid @RequestBody MembershipKitItemRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Kit item added successfully",
                        kitService.addKitItem(currentUser.getUserId(), applicationId, request)
                ));
    }

    @PatchMapping("/applications/{applicationId:\\d+}/kit/items/{itemId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipKitResponse>> updateKitItemQuantity(
            @PathVariable Long applicationId,
            @PathVariable Long itemId,
            @Valid @RequestBody MembershipKitItemQuantityRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Kit item quantity updated successfully",
                kitService.updateKitItemQuantity(currentUser.getUserId(), applicationId, itemId, request)
        ));
    }

    @DeleteMapping("/applications/{applicationId:\\d+}/kit/items/{itemId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipKitResponse>> removeKitItem(
            @PathVariable Long applicationId,
            @PathVariable Long itemId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Kit item removed successfully",
                kitService.removeKitItem(currentUser.getUserId(), applicationId, itemId)
        ));
    }

    @PostMapping("/applications/{applicationId:\\d+}/submit")
    public ResponseEntity<ApiResponse<MembershipApplicationResponse>> submitApplicationAndKit(
            @PathVariable Long applicationId,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Application and kit locked; ready for payment",
                applicationService.finalizeApplicationForPayment(currentUser.getUserId(), applicationId)
        ));
    }

    @PostMapping("/applications/{applicationId:\\d+}/payment")
    public ResponseEntity<ApiResponse<MembershipPaymentResponse>> initiateApplicationPayment(
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) InitiateMembershipPaymentRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        MembershipPaymentResponse payment = membershipService.initiateApplicationPayment(
                currentUser.getUserId(), applicationId, request
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership payment initiated successfully", payment));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MembershipResponse>> getMyMembership(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership retrieved successfully",
                membershipService.getCurrentMembership(currentUser.getUserId())
        ));
    }

    @GetMapping("/me/history")
    public ResponseEntity<ApiResponse<List<MembershipStatusHistoryResponse>>> getMyStatusHistory(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership history retrieved successfully",
                membershipService.getMyStatusHistory(currentUser.getUserId())
        ));
    }

    @GetMapping("/me/benefits")
    public ResponseEntity<ApiResponse<List<MembershipBenefitResponse>>> getMyBenefits(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership benefits retrieved successfully",
                benefitService.getMyActiveBenefits(currentUser.getUserId())
        ));
    }

    @PostMapping("/me/benefits/usage")
    public ResponseEntity<ApiResponse<BenefitUsageResponse>> requestBenefitUsage(
            @Valid @RequestBody BenefitUsageRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        BenefitUsageResponse usage = benefitService.recordBenefitUsage(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Benefit usage request recorded", usage));
    }

    @GetMapping("/me/benefits/usage")
    public ResponseEntity<ApiResponse<List<BenefitUsageResponse>>> getMyBenefitUsage(Authentication authentication) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership benefit usage retrieved successfully",
                benefitService.getMyBenefitUsageHistory(currentUser.getUserId())
        ));
    }

    @PostMapping("/me/renew")
    public ResponseEntity<ApiResponse<MembershipRenewalResponse>> renewMembership(
            @Valid @RequestBody(required = false) MembershipRenewalRequest request,
            Authentication authentication
    ) {
        User currentUser = userResolver.requireActiveAuthenticatedUser(authentication);
        MembershipRenewalResponse renewal = membershipService.initiateRenewal(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership renewal initiated", renewal));
    }
}
