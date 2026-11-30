package com.goldenlife.backend.modules.marketing.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.marketing.dto.request.CreateCampaignRequest;
import com.goldenlife.backend.modules.marketing.dto.request.CreateCouponRequest;
import com.goldenlife.backend.modules.marketing.dto.request.CreatePromotionRequest;
import com.goldenlife.backend.modules.marketing.dto.response.CampaignResponse;
import com.goldenlife.backend.modules.marketing.dto.response.CouponResponse;
import com.goldenlife.backend.modules.marketing.dto.response.PromotionResponse;
import com.goldenlife.backend.modules.marketing.service.MarketingService;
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

@RestController
@RequestMapping("/api/v1/admin/marketing")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','FINANCE_ADMIN','SERVICE_COORDINATOR')")
public class AdminMarketingController {

    private final MarketingService marketingService;
    private final AuthenticatedUserService authenticatedUserService;

    public AdminMarketingController(
            MarketingService marketingService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.marketingService = marketingService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/campaigns")
    public ResponseEntity<ApiResponse<CampaignResponse>> createCampaign(
            @Valid @RequestBody CreateCampaignRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Campaign created", marketingService.createCampaign(request, actorId)));
    }

    @GetMapping("/campaigns")
    public ResponseEntity<ApiResponse<Page<CampaignResponse>>> listCampaigns(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Campaigns retrieved", marketingService.listCampaigns(pageable)));
    }

    @GetMapping("/campaigns/{campaignId:\\d+}")
    public ResponseEntity<ApiResponse<CampaignResponse>> getCampaign(@PathVariable Long campaignId) {
        return ResponseEntity.ok(ApiResponse.success("Campaign retrieved", marketingService.getCampaign(campaignId)));
    }

    @PostMapping("/promotions")
    public ResponseEntity<ApiResponse<PromotionResponse>> createPromotion(
            @Valid @RequestBody CreatePromotionRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Promotion created", marketingService.createPromotion(request, actorId)));
    }

    @GetMapping("/promotions")
    public ResponseEntity<ApiResponse<Page<PromotionResponse>>> listPromotions(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Promotions retrieved", marketingService.listPromotions(pageable)));
    }

    @PostMapping("/coupons")
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(
            @Valid @RequestBody CreateCouponRequest request,
            Authentication authentication
    ) {
        Long actorId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Coupon created", marketingService.createCoupon(request, actorId)));
    }

    @GetMapping("/coupons")
    public ResponseEntity<ApiResponse<Page<CouponResponse>>> listCoupons(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success("Coupons retrieved", marketingService.listCoupons(pageable)));
    }
}
