package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CustomerAnalyticsResponse(
        AnalyticsCommonDtos.DateRangeMetadata dateRange,
        long totalCustomers,
        long activeCustomers,
        long inactiveCustomers,
        long newRegistrations,
        long orderingCustomers,
        long repeatCustomers,
        BigDecimal repeatCustomerRatePercent,
        BigDecimal averageOrdersPerCustomer,
        BigDecimal averageCustomerSpend,
        List<AnalyticsCommonDtos.TimeSeriesPoint> registrationTrend,
        List<AnalyticsCommonDtos.BreakdownItem> orderFrequencySegments
) {
}
