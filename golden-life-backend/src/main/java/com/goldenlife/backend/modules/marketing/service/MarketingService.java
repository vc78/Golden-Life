package com.goldenlife.backend.modules.marketing.service;

import com.goldenlife.backend.modules.marketing.dto.request.*;
import com.goldenlife.backend.modules.marketing.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MarketingService {

    CampaignResponse createCampaign(CreateCampaignRequest request, Long actorUserId);

    Page<CampaignResponse> listCampaigns(Pageable pageable);

    CampaignResponse getCampaign(Long campaignId);

    PromotionResponse createPromotion(CreatePromotionRequest request, Long actorUserId);

    Page<PromotionResponse> listPromotions(Pageable pageable);

    CouponResponse createCoupon(CreateCouponRequest request, Long actorUserId);

    Page<CouponResponse> listCoupons(Pageable pageable);

    CouponValidationResponse validateCoupon(CouponValidationRequest request);

    RedemptionResponse redeemCoupon(CouponRedemptionRequest request, Long userId);
}
