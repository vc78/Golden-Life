package com.goldenlife.backend.modules.marketing.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.marketing.dto.request.CouponRedemptionRequest;
import com.goldenlife.backend.modules.marketing.dto.request.CouponValidationRequest;
import com.goldenlife.backend.modules.marketing.dto.response.CouponValidationResponse;
import com.goldenlife.backend.modules.marketing.dto.response.RedemptionResponse;
import com.goldenlife.backend.modules.marketing.service.MarketingService;
import com.goldenlife.backend.modules.user.service.AuthenticatedUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/marketing")
public class MarketingController {

    private final MarketingService marketingService;
    private final AuthenticatedUserService authenticatedUserService;

    public MarketingController(
            MarketingService marketingService,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.marketingService = marketingService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping("/coupons/validate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @Valid @RequestBody CouponValidationRequest request,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        CouponValidationRequest authoritative = new CouponValidationRequest(
                request.couponCode(),
                userId,
                request.orderAmount(),
                request.productIds(),
                request.categoryIds(),
                request.hasMembership()
        );
        return ResponseEntity.ok(ApiResponse.success(
                "Coupon evaluated",
                marketingService.validateCoupon(authoritative)
        ));
    }

    @PostMapping("/coupons/redeem")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RedemptionResponse>> redeemCoupon(
            @Valid @RequestBody CouponRedemptionRequest request,
            Authentication authentication
    ) {
        Long userId = authenticatedUserService.requireActiveAuthenticatedUser(authentication).getUserId();
        return ResponseEntity.ok(ApiResponse.success(
                "Coupon redeemed successfully",
                marketingService.redeemCoupon(request, userId)
        ));
    }
}
