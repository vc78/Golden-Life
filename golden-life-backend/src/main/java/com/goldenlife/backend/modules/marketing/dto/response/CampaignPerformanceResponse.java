package com.goldenlife.backend.modules.marketing.dto.response;

import java.math.BigDecimal;

public record CampaignPerformanceResponse(
        Long campaignId,
        String campaignName,
        long totalImpressions,
        long totalClicks,
        long totalCouponApplied,
        long totalPurchases,
        long uniqueUsers,
        long totalRedemptions,
        BigDecimal totalDiscountAmount,
        BigDecimal attributedRevenue,
        double conversionRate
) {}
