package com.goldenlife.backend.modules.marketing.dto.response;

import java.math.BigDecimal;

public record MarketingDashboardResponse(
        long activeCampaigns,
        long scheduledCampaigns,
        long completedCampaigns,
        long cancelledCampaigns,
        long activePromotions,
        long expiredPromotions,
        long totalCouponsCreated,
        long activeCoupons,
        long totalRedemptions,
        BigDecimal totalDiscountGranted,
        long segmentAllCustomers,
        long segmentNewCustomers,
        long segmentRepeatCustomers,
        long segmentHighValueCustomers,
        long segmentInactiveCustomers,
        long segmentActiveMembers
) {}
