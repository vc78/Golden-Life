package com.goldenlife.backend.modules.marketing.eligibility;

import com.goldenlife.backend.modules.marketing.entity.CouponCode;
import com.goldenlife.backend.modules.marketing.entity.Promotion;
import com.goldenlife.backend.modules.marketing.entity.PromotionRule;
import com.goldenlife.backend.modules.marketing.enums.PromotionRuleType;
import com.goldenlife.backend.modules.marketing.enums.PromotionStatus;
import com.goldenlife.backend.modules.marketing.enums.PromotionType;
import com.goldenlife.backend.modules.marketing.enums.CouponStatus;
import com.goldenlife.backend.modules.marketing.repository.CouponRedemptionRepository;
import com.goldenlife.backend.modules.marketing.repository.PromotionRuleRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Authoritative promotion eligibility engine.
 *
 * <p>All discount calculations happen here. The frontend must never submit
 * discount values; it must only submit the coupon code and order details.</p>
 *
 * <p><b>Attribution rule:</b> An order is attributed to a campaign only when
 * a successful APPLIED redemption record exists for that order. No other
 * inference is made.</p>
 */
@Component
public class PromotionEligibilityEngine {

    private final CouponRedemptionRepository redemptionRepository;
    private final PromotionRuleRepository ruleRepository;

    public PromotionEligibilityEngine(
            CouponRedemptionRepository redemptionRepository,
            PromotionRuleRepository ruleRepository
    ) {
        this.redemptionRepository = redemptionRepository;
        this.ruleRepository = ruleRepository;
    }

    /**
     * Evaluates whether a coupon is eligible for the given context and
     * calculates the authoritative discount if eligible.
     */
    public EligibilityResult evaluate(CouponCode coupon, EligibilityContext ctx) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Coupon status
        if (coupon.getCouponStatus() != CouponStatus.ACTIVE) {
            return EligibilityResult.rejected("Coupon is not active");
        }

        // 2. Coupon date window
        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {
            return EligibilityResult.rejected("Coupon is not valid at this time");
        }

        // 3. Coupon overall usage limit
        if (coupon.getUsageLimit() != null) {
            long used = redemptionRepository.countAppliedRedemptionsByCoupon(coupon.getCouponCodeId());
            if (used >= coupon.getUsageLimit()) {
                return EligibilityResult.rejected("Coupon usage limit has been reached");
            }
        }

        // 4. Single-use check
        if (coupon.isSingleUse()) {
            long used = redemptionRepository.countAppliedRedemptionsByCoupon(coupon.getCouponCodeId());
            if (used >= 1) {
                return EligibilityResult.rejected("Coupon is single-use and has already been redeemed");
            }
        }

        // 5. Per-customer coupon limit
        if (coupon.getUsageLimitPerCustomer() != null) {
            long customerUsed = redemptionRepository.countAppliedRedemptionsByCouponAndUser(
                    coupon.getCouponCodeId(), ctx.userId());
            if (customerUsed >= coupon.getUsageLimitPerCustomer()) {
                return EligibilityResult.rejected("You have reached the per-customer usage limit for this coupon");
            }
        }

        // 6. Check attached promotion
        Promotion promotion = coupon.getPromotion();

        if (promotion.getPromotionStatus() != PromotionStatus.ACTIVE) {
            return EligibilityResult.rejected("The associated promotion is not active");
        }

        if (now.isBefore(promotion.getStartDate()) || now.isAfter(promotion.getEndDate())) {
            return EligibilityResult.rejected("The promotion is not valid at this time");
        }

        // 7. Promotion overall usage limit
        if (promotion.getUsageLimit() != null &&
                promotion.getTotalUsageCount() >= promotion.getUsageLimit()) {
            return EligibilityResult.rejected("Promotion usage limit has been reached");
        }

        // 8. Per-customer promotion limit
        if (promotion.getUsageLimitPerCustomer() != null) {
            long customerUsed = redemptionRepository.countAppliedRedemptionsByPromotionAndUser(
                    promotion.getPromotionId(), ctx.userId());
            if (customerUsed >= promotion.getUsageLimitPerCustomer()) {
                return EligibilityResult.rejected("You have reached the per-customer usage limit for this promotion");
            }
        }

        // 9. Minimum order amount
        if (ctx.orderAmount().compareTo(promotion.getMinimumOrderAmount()) < 0) {
            return EligibilityResult.rejected(
                    "Minimum order amount of ₹" + promotion.getMinimumOrderAmount() + " is required");
        }

        // 10. Evaluate promotion rules
        List<PromotionRule> rules = ruleRepository.findByPromotion_PromotionIdAndIsActiveTrue(
                promotion.getPromotionId());

        for (PromotionRule rule : rules) {
            EligibilityResult ruleResult = evaluateRule(rule, ctx);
            if (!ruleResult.eligible() && rule.isMandatory()) {
                return ruleResult;
            }
        }

        // 11. Calculate discount
        BigDecimal discount = calculateDiscount(promotion, ctx.orderAmount());

        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            return EligibilityResult.rejected("Discount amount would be zero");
        }

        // 12. Never exceed the order amount
        if (discount.compareTo(ctx.orderAmount()) > 0) {
            discount = ctx.orderAmount();
        }

        return EligibilityResult.approved(discount);
    }

    // ——— Discount calculation ———

    public BigDecimal calculateDiscount(Promotion promotion, BigDecimal orderAmount) {
        BigDecimal discount;

        switch (promotion.getPromotionType()) {
            case PERCENTAGE_DISCOUNT, MEMBERSHIP_DISCOUNT -> {
                discount = orderAmount.multiply(promotion.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                if (promotion.getMaximumDiscountAmount() != null) {
                    discount = discount.min(promotion.getMaximumDiscountAmount());
                }
            }
            case FIXED_DISCOUNT, SPECIAL_OFFER -> {
                discount = promotion.getDiscountValue();
                if (promotion.getMaximumDiscountAmount() != null) {
                    discount = discount.min(promotion.getMaximumDiscountAmount());
                }
            }
            case FREE_DELIVERY -> discount = promotion.getDiscountValue();
            case BUY_X_GET_Y -> discount = promotion.getDiscountValue();
            default -> discount = BigDecimal.ZERO;
        }

        // Safety: discount cannot exceed order amount
        return discount.min(orderAmount).max(BigDecimal.ZERO);
    }

    // ——— Rule evaluation ———

    private EligibilityResult evaluateRule(PromotionRule rule, EligibilityContext ctx) {
        Map<String, Object> value = rule.getRuleValue();

        return switch (rule.getRuleType()) {
            case MINIMUM_ORDER_AMOUNT -> {
                BigDecimal min = getBigDecimal(value, "amount");
                yield ctx.orderAmount().compareTo(min) >= 0
                        ? EligibilityResult.approved(BigDecimal.ZERO)
                        : EligibilityResult.rejected("Minimum order amount of ₹" + min + " required");
            }
            case SPECIFIC_PRODUCT -> {
                List<?> ids = getList(value, "productIds");
                boolean match = ids.stream().anyMatch(id -> ctx.productIds().contains(toLong(id)));
                yield match ? EligibilityResult.approved(BigDecimal.ZERO)
                        : EligibilityResult.rejected("Coupon is not applicable to any item in your cart");
            }
            case PRODUCT_CATEGORY -> {
                List<?> ids = getList(value, "categoryIds");
                boolean match = ids.stream().anyMatch(id -> ctx.categoryIds().contains(toLong(id)));
                yield match ? EligibilityResult.approved(BigDecimal.ZERO)
                        : EligibilityResult.rejected("Coupon is not applicable to any category in your cart");
            }
            case MEMBERSHIP_REQUIRED -> {
                Boolean required = (Boolean) value.getOrDefault("required", true);
                yield (!required || ctx.hasMembership())
                        ? EligibilityResult.approved(BigDecimal.ZERO)
                        : EligibilityResult.rejected("This coupon requires an active membership");
            }
            case FIRST_ORDER_ONLY -> {
                yield ctx.isFirstOrder()
                        ? EligibilityResult.approved(BigDecimal.ZERO)
                        : EligibilityResult.rejected("This coupon is valid only on your first order");
            }
            case CUSTOMER_TYPE -> EligibilityResult.approved(BigDecimal.ZERO); // Extended by business config
            case MINIMUM_QUANTITY -> EligibilityResult.approved(BigDecimal.ZERO); // Items passed by caller
            default -> EligibilityResult.approved(BigDecimal.ZERO);
        };
    }

    // ——— Helpers ———

    private BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        if (v instanceof String s) return new BigDecimal(s);
        return BigDecimal.ZERO;
    }

    @SuppressWarnings("unchecked")
    private List<?> getList(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v instanceof List<?> l) return l;
        return List.of();
    }

    private Long toLong(Object v) {
        if (v instanceof Number n) return n.longValue();
        if (v instanceof String s) return Long.parseLong(s);
        return -1L;
    }
}
