package com.goldenlife.backend.modules.membership.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.dto.request.ApplicationDecisionRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipBenefitRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipPlanRequest;
import com.goldenlife.backend.modules.membership.dto.request.MembershipStatusUpdateRequest;
import com.goldenlife.backend.modules.membership.dto.request.PlanBenefitAttachRequest;
import com.goldenlife.backend.modules.membership.dto.response.MembershipApplicationResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipBenefitResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPagedResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipPlanResponse;
import com.goldenlife.backend.modules.membership.dto.response.MembershipResponse;
import com.goldenlife.backend.modules.membership.enums.MembershipStatus;
import com.goldenlife.backend.modules.membership.service.MembershipApplicationService;
import com.goldenlife.backend.modules.membership.service.MembershipPlanService;
import com.goldenlife.backend.modules.membership.service.MembershipService;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','SERVICE_COORDINATOR') or hasAuthority('SERVICE_MANAGE')")
public class AdminMembershipController {

    private final MembershipService membershipService;
    private final MembershipApplicationService applicationService;
    private final MembershipPlanService planService;
    private final AuthorizationEvaluationService evaluationService;
    private final SecurityContextUserResolver userResolver;

    public AdminMembershipController(
            MembershipService membershipService,
            MembershipApplicationService applicationService,
            MembershipPlanService planService,
            AuthorizationEvaluationService evaluationService,
            SecurityContextUserResolver userResolver
    ) {
        this.membershipService = membershipService;
        this.applicationService = applicationService;
        this.planService = planService;
        this.evaluationService = evaluationService;
        this.userResolver = userResolver;
    }

    @GetMapping("/memberships")
    public ResponseEntity<ApiResponse<MembershipPagedResponse<MembershipResponse>>> listMemberships(
            @RequestParam(required = false) MembershipStatus status,
            @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        return ResponseEntity.ok(ApiResponse.success(
                "Memberships retrieved successfully",
                membershipService.listMembershipsForAdmin(status, pageable)
        ));
    }

    @GetMapping("/memberships/{membershipId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipResponse>> getMembership(
            @PathVariable Long membershipId,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership retrieved successfully",
                membershipService.getAdminMembership(membershipId)
        ));
    }

    @PostMapping("/memberships/applications/{applicationId:\\d+}/approve")
    public ResponseEntity<ApiResponse<MembershipApplicationResponse>> approveApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) ApplicationDecisionRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership application approved",
                applicationService.approveApplication(admin.getUserId(), applicationId, request)
        ));
    }

    @PostMapping("/memberships/applications/{applicationId:\\d+}/reject")
    public ResponseEntity<ApiResponse<MembershipApplicationResponse>> rejectApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) ApplicationDecisionRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership application rejected",
                applicationService.rejectApplication(admin.getUserId(), applicationId, request)
        ));
    }

    @PatchMapping("/memberships/{membershipId:\\d+}/status")
    public ResponseEntity<ApiResponse<MembershipResponse>> updateMembershipStatus(
            @PathVariable Long membershipId,
            @Valid @RequestBody MembershipStatusUpdateRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        User admin = userResolver.requireActiveAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership status updated successfully",
                membershipService.updateMembershipStatusAsAdmin(admin.getUserId(), membershipId, request)
        ));
    }

    @GetMapping("/membership-plans")
    public ResponseEntity<ApiResponse<List<MembershipPlanResponse>>> listAllPlans(Authentication authentication) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        return ResponseEntity.ok(ApiResponse.success(
                "All membership plans retrieved successfully",
                planService.getAllPlansForAdmin()
        ));
    }

    @PostMapping("/membership-plans")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> createPlan(
            @Valid @RequestBody MembershipPlanRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        MembershipPlanResponse created = planService.createPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership plan created successfully", created));
    }

    @PatchMapping("/membership-plans/{planId:\\d+}")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> updatePlan(
            @PathVariable Long planId,
            @Valid @RequestBody MembershipPlanRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        return ResponseEntity.ok(ApiResponse.success(
                "Membership plan updated successfully",
                planService.updatePlan(planId, request)
        ));
    }

    @PostMapping("/membership-benefits")
    public ResponseEntity<ApiResponse<MembershipBenefitResponse>> createBenefit(
            @Valid @RequestBody MembershipBenefitRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        MembershipBenefitResponse created = planService.createBenefit(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Membership benefit created successfully", created));
    }

    @PostMapping("/membership-plans/{planId:\\d+}/benefits")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> attachBenefit(
            @PathVariable Long planId,
            @Valid @RequestBody PlanBenefitAttachRequest request,
            Authentication authentication
    ) {
        evaluationService.requirePermission(authentication, MembershipConstants.PERMISSION_SERVICE_MANAGE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Benefit attached to membership plan",
                        planService.attachBenefitToPlan(planId, request)
                ));
    }
}
