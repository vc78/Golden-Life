package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ExecutiveDashboardResponse(
        AnalyticsCommonDtos.DateRangeMetadata dateRange,
        long totalCustomers,
        long newCustomerRegistrations,
        long activeCustomers,
        long totalOrders,
        long completedOrders,
        long cancelledOrders,
        BigDecimal grossOrderValue,
        BigDecimal confirmedPaymentTotal,
        BigDecimal processedRefundTotal,
        BigDecimal netCashCollected,
        String netCashCalculationNote,
        long activeMemberships,
        BigDecimal membershipRevenue,
        long totalProducts,
        long lowStockProductsCount,
        long pendingDeliveriesCount,
        long openSupportTicketsCount,
        List<AnalyticsCommonDtos.KpiCard> kpiCards
) {
}
