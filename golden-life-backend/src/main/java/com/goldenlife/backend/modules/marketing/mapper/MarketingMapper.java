package com.goldenlife.backend.modules.marketing.mapper;

import com.goldenlife.backend.modules.marketing.dto.response.*;
import com.goldenlife.backend.modules.marketing.entity.*;
import org.springframework.stereotype.Component;

@Component
public class MarketingMapper {

    // ——— Campaign ———

    public CampaignResponse toCampaignResponse(MarketingCampaign c) {
        return new CampaignResponse(
                c.getMarketingCampaignId(),
                c.getCampaignName(),
                c.getCampaignCode(),
                c.getCampaignDescription(),
                c.getCampaignType(),
                c.getCampaignStatus(),
                c.getStartDate(),
                c.getEndDate(),
                c.getBudget(),
                c.getActualSpend(),
                c.getTargetCustomerCount(),
                c.getCreatedBy() != null ? c.getCreatedBy().getUserId() : null,
                c.getCreatedBy() != null ? c.getCreatedBy().getFullName() : null,
                c.getApprovedBy() != null ? c.getApprovedBy().getUserId() : null,
                c.getApprovedAt(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }

    // ——— Channel ———

    public ChannelResponse toChannelResponse(MarketingChannel ch) {
        return new ChannelResponse(
                ch.getMarketingChannelId(),
                ch.getChannelName(),
                ch.getChannelCode(),
                ch.getChannelType(),
                ch.getPlatformName(),
                ch.getChannelDescription(),
                ch.isActive(),
                ch.getCreatedAt()
        );
    }

    // ——— Campaign Channel ———

    public CampaignChannelResponse toCampaignChannelResponse(CampaignChannel cc) {
        return new CampaignChannelResponse(
                cc.getCampaignChannelId(),
                cc.getCampaign().getMarketingCampaignId(),
                cc.getChannel().getMarketingChannelId(),
                cc.getChannel().getChannelName(),
                cc.getChannel().getChannelCode(),
                cc.getChannelCampaignReference(),
                cc.getChannelStatus(),
                cc.getChannelBudget(),
                cc.getActualSpend(),
                cc.getScheduledStartAt(),
                cc.getScheduledEndAt(),
                cc.getLaunchedAt(),
                cc.getCompletedAt(),
                cc.getCreatedAt()
        );
    }

    // ——— Audience ———

    public AudienceResponse toAudienceResponse(CampaignAudience a) {
        return new AudienceResponse(
                a.getCampaignAudienceId(),
                a.getCampaign().getMarketingCampaignId(),
                a.getAudienceName(),
                a.getAudienceDescription(),
                a.getAudienceType(),
                a.getAudienceCriteria(),
                a.getEstimatedCustomerCount(),
                a.getActualCustomerCount(),
                a.isConsentRequired(),
                a.getAudienceStatus(),
                a.getCreatedAt()
        );
    }

    // ——— Promotion ———

    public PromotionResponse toPromotionResponse(Promotion p) {
        return new PromotionResponse(
                p.getPromotionId(),
                p.getPromotionName(),
                p.getPromotionCode(),
                p.getPromotionDescription(),
                p.getPromotionType(),
                p.getDiscountValue(),
                p.getMaximumDiscountAmount(),
                p.getMinimumOrderAmount(),
                p.getPromotionStatus(),
                p.getApplicableTo(),
                p.getUsageLimit(),
                p.getUsageLimitPerCustomer(),
                p.getTotalUsageCount(),
                p.getStartDate(),
                p.getEndDate(),
                p.getCreatedBy() != null ? p.getCreatedBy().getUserId() : null,
                p.getApprovedAt(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }

    // ——— Promotion Rule ———

    public PromotionRuleResponse toPromotionRuleResponse(PromotionRule r) {
        return new PromotionRuleResponse(
                r.getPromotionRuleId(),
                r.getPromotion().getPromotionId(),
                r.getRuleName(),
                r.getRuleType(),
                r.getComparisonOperator(),
                r.getRuleValue(),
                r.isMandatory(),
                r.isActive(),
                r.getCreatedAt()
        );
    }

    // ——— Coupon ———

    public CouponResponse toCouponResponse(CouponCode c) {
        return new CouponResponse(
                c.getCouponCodeId(),
                c.getPromotion().getPromotionId(),
                c.getPromotion().getPromotionName(),
                c.getCouponCode(),
                c.getCouponDescription(),
                c.getCouponStatus(),
                c.getUsageLimit(),
                c.getUsageLimitPerCustomer(),
                c.getTotalRedemptionCount(),
                c.getValidFrom(),
                c.getValidUntil(),
                c.isSingleUse(),
                c.getCreatedBy() != null ? c.getCreatedBy().getUserId() : null,
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }

    // ——— Redemption ———

    public RedemptionResponse toRedemptionResponse(CouponRedemption r) {
        return new RedemptionResponse(
                r.getCouponRedemptionId(),
                r.getCouponCode().getCouponCodeId(),
                r.getCouponCode().getCouponCode(),
                r.getPromotion().getPromotionId(),
                r.getPromotion().getPromotionName(),
                r.getOrder().getOrderId(),
                r.getDiscountAmount(),
                r.getRedemptionStatus(),
                r.getIdempotencyKey(),
                r.getRedeemedAt(),
                r.getReversedAt(),
                r.getCreatedAt()
        );
    }
}
