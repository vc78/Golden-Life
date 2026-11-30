package com.goldenlife.backend.modules.marketing.service.impl;

import com.goldenlife.backend.common.exception.BusinessRuleException;
import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.modules.marketing.dto.request.*;
import com.goldenlife.backend.modules.marketing.dto.response.*;
import com.goldenlife.backend.modules.marketing.eligibility.EligibilityContext;
import com.goldenlife.backend.modules.marketing.eligibility.EligibilityResult;
import com.goldenlife.backend.modules.marketing.eligibility.PromotionEligibilityEngine;
import com.goldenlife.backend.modules.marketing.entity.*;
import com.goldenlife.backend.modules.marketing.enums.*;
import com.goldenlife.backend.modules.marketing.exception.CouponValidationException;
import com.goldenlife.backend.modules.marketing.exception.MarketingResourceNotFoundException;
import com.goldenlife.backend.modules.marketing.mapper.MarketingMapper;
import com.goldenlife.backend.modules.marketing.repository.*;
import com.goldenlife.backend.modules.marketing.service.MarketingService;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import com.goldenlife.backend.modules.order.repository.OrderEntityRepository;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MarketingServiceImpl implements MarketingService {

    private final MarketingCampaignRepository campaignRepository;
    private final PromotionRepository promotionRepository;
    private final CouponCodeRepository couponCodeRepository;
    private final CouponRedemptionRepository redemptionRepository;
    private final PromotionEligibilityEngine eligibilityEngine;
    private final MarketingMapper mapper;
    private final UserRepository userRepository;
    private final OrderEntityRepository orderRepository;

    public MarketingServiceImpl(
            MarketingCampaignRepository campaignRepository,
            PromotionRepository promotionRepository,
            CouponCodeRepository couponCodeRepository,
            CouponRedemptionRepository redemptionRepository,
            PromotionEligibilityEngine eligibilityEngine,
            MarketingMapper mapper,
            UserRepository userRepository,
            OrderEntityRepository orderRepository
    ) {
        this.campaignRepository = campaignRepository;
        this.promotionRepository = promotionRepository;
        this.couponCodeRepository = couponCodeRepository;
        this.redemptionRepository = redemptionRepository;
        this.eligibilityEngine = eligibilityEngine;
        this.mapper = mapper;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public CampaignResponse createCampaign(CreateCampaignRequest request, Long actorUserId) {
        String code = request.campaignCode().trim().toUpperCase();
        if (campaignRepository.existsByCampaignCode(code)) {
            throw new DuplicateResourceException("Campaign code already exists: " + code);
        }
        MarketingCampaign campaign = new MarketingCampaign();
        campaign.setCampaignName(request.campaignName().trim());
        campaign.setCampaignCode(code);
        campaign.setCampaignDescription(request.campaignDescription());
        campaign.setCampaignType(request.campaignType());
        campaign.setCampaignStatus(CampaignStatus.DRAFT);
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setBudget(request.budget());
        campaign.setTargetCustomerCount(request.targetCustomerCount());
        if (actorUserId != null) {
            userRepository.findById(actorUserId).ifPresent(campaign::setCreatedBy);
        }
        return mapper.toCampaignResponse(campaignRepository.save(campaign));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CampaignResponse> listCampaigns(Pageable pageable) {
        return campaignRepository.findAll(pageable).map(mapper::toCampaignResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CampaignResponse getCampaign(Long campaignId) {
        MarketingCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new MarketingResourceNotFoundException("Campaign not found: " + campaignId));
        return mapper.toCampaignResponse(campaign);
    }

    @Override
    @Transactional
    public PromotionResponse createPromotion(CreatePromotionRequest request, Long actorUserId) {
        String code = request.promotionCode().trim().toUpperCase();
        if (promotionRepository.existsByPromotionCode(code)) {
            throw new DuplicateResourceException("Promotion code already exists: " + code);
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new BusinessRuleException("Promotion endDate cannot be before startDate");
        }
        Promotion promotion = new Promotion();
        promotion.setPromotionName(request.promotionName().trim());
        promotion.setPromotionCode(code);
        promotion.setPromotionDescription(request.promotionDescription());
        promotion.setPromotionType(request.promotionType());
        promotion.setDiscountValue(request.discountValue());
        promotion.setMaximumDiscountAmount(request.maximumDiscountAmount());
        promotion.setMinimumOrderAmount(request.minimumOrderAmount());
        promotion.setApplicableTo(request.applicableTo());
        promotion.setUsageLimit(request.usageLimit());
        promotion.setUsageLimitPerCustomer(request.usageLimitPerCustomer());
        promotion.setStartDate(request.startDate());
        promotion.setEndDate(request.endDate());
        promotion.setPromotionStatus(PromotionStatus.ACTIVE);
        if (actorUserId != null) {
            userRepository.findById(actorUserId).ifPresent(promotion::setCreatedBy);
        }
        return mapper.toPromotionResponse(promotionRepository.save(promotion));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PromotionResponse> listPromotions(Pageable pageable) {
        return promotionRepository.findAll(pageable).map(mapper::toPromotionResponse);
    }

    @Override
    @Transactional
    public CouponResponse createCoupon(CreateCouponRequest request, Long actorUserId) {
        String code = request.couponCode().trim().toUpperCase();
        if (couponCodeRepository.existsByCouponCode(code)) {
            throw new DuplicateResourceException("Coupon code already exists: " + code);
        }
        if (request.validUntil().isBefore(request.validFrom())) {
            throw new BusinessRuleException("Coupon validUntil cannot be before validFrom");
        }
        Promotion promotion = promotionRepository.findById(request.promotionId())
                .orElseThrow(() -> new MarketingResourceNotFoundException("Promotion not found: " + request.promotionId()));

        CouponCode coupon = new CouponCode();
        coupon.setPromotion(promotion);
        coupon.setCouponCode(code);
        coupon.setCouponDescription(request.couponDescription());
        coupon.setUsageLimit(request.usageLimit());
        coupon.setUsageLimitPerCustomer(request.usageLimitPerCustomer());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());
        coupon.setSingleUse(request.isSingleUse());
        coupon.setCouponStatus(CouponStatus.ACTIVE);
        return mapper.toCouponResponse(couponCodeRepository.save(coupon));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CouponResponse> listCoupons(Pageable pageable) {
        return couponCodeRepository.findAll(pageable).map(mapper::toCouponResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(CouponValidationRequest request) {
        String code = request.couponCode().trim().toUpperCase();
        Optional<CouponCode> couponOpt = couponCodeRepository.findByCouponCode(code);
        if (couponOpt.isEmpty()) {
            return new CouponValidationResponse(
                    false, "Coupon code not found", code, null, null,
                    BigDecimal.ZERO, request.orderAmount(), request.orderAmount()
            );
        }
        CouponCode coupon = couponOpt.get();
        EligibilityContext ctx = new EligibilityContext(
                request.userId(),
                request.orderAmount(),
                request.productIds() != null ? request.productIds() : List.of(),
                request.categoryIds() != null ? request.categoryIds() : List.of(),
                request.hasMembership(),
                false
        );
        EligibilityResult result = eligibilityEngine.evaluate(coupon, ctx);
        BigDecimal discount = result.eligible() ? result.calculatedDiscountAmount() : BigDecimal.ZERO;
        BigDecimal effective = request.orderAmount().subtract(discount).max(BigDecimal.ZERO);
        return new CouponValidationResponse(
                result.eligible(),
                result.rejectionReason(),
                coupon.getCouponCode(),
                coupon.getPromotion().getPromotionId(),
                coupon.getPromotion().getPromotionName(),
                discount,
                request.orderAmount(),
                effective
        );
    }

    @Override
    @Transactional
    public RedemptionResponse redeemCoupon(CouponRedemptionRequest request, Long userId) {
        Optional<CouponRedemption> existing = redemptionRepository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            return mapper.toRedemptionResponse(existing.get());
        }

        String code = request.couponCode().trim().toUpperCase();
        CouponCode coupon = couponCodeRepository.findByCouponCodeForUpdate(code)
                .orElseThrow(() -> new MarketingResourceNotFoundException("Coupon not found: " + code));

        EligibilityContext ctx = new EligibilityContext(
                userId,
                request.orderAmount(),
                request.productIds() != null ? request.productIds() : List.of(),
                request.categoryIds() != null ? request.categoryIds() : List.of(),
                request.hasMembership(),
                false
        );
        EligibilityResult result = eligibilityEngine.evaluate(coupon, ctx);
        if (!result.eligible()) {
            throw new CouponValidationException(result.rejectionReason());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new MarketingResourceNotFoundException("User not found: " + userId));
        OrderEntity order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new MarketingResourceNotFoundException("Order not found: " + request.orderId()));

        CouponRedemption redemption = new CouponRedemption();
        redemption.setCouponCode(coupon);
        redemption.setPromotion(coupon.getPromotion());
        redemption.setUser(user);
        redemption.setOrder(order);
        redemption.setDiscountAmount(result.calculatedDiscountAmount());
        redemption.setRedemptionStatus(RedemptionStatus.APPLIED);
        redemption.setIdempotencyKey(request.idempotencyKey());
        redemption.setRedeemedAt(LocalDateTime.now());

        return mapper.toRedemptionResponse(redemptionRepository.save(redemption));
    }
}
