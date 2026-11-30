package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record MembershipAnalyticsResponse(
        AnalyticsCommonDtos.DateRangeMetadata dateRange,
        long totalApplications,
        long pendingApplications,
        long rejectedApplications,
        long activeMemberships,
        long newActivationsInPeriod,
        BigDecimal membershipRevenueCollected,
        long benefitUsageRequests,
        long completedBenefitUsages,
        long kitsDelivered,
        long kitsPendingDispatch,
        List<AnalyticsCommonDtos.BreakdownItem> planDistribution
) {
}
