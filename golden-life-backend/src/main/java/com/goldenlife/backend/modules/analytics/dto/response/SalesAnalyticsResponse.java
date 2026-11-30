package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record SalesAnalyticsResponse(
        AnalyticsCommonDtos.DateRangeMetadata dateRange,
        String granularity,
        long totalOrders,
        long nonCancelledOrders,
        long cancelledOrders,
        BigDecimal grossOrderValue,
        BigDecimal confirmedPaymentCollections,
        BigDecimal processedRefunds,
        BigDecimal netCashCollected,
        BigDecimal averageOrderValue,
        BigDecimal previousPeriodGrossOrderValue,
        BigDecimal grossOrderGrowthPercent,
        List<AnalyticsCommonDtos.TimeSeriesPoint> salesTrend,
        List<ProductSalesRankItem> topSellingProducts,
        List<AnalyticsCommonDtos.BreakdownItem> categorySales
) {
    public record ProductSalesRankItem(
            Long productId,
            String productName,
            BigDecimal unitsSold,
            BigDecimal revenue
    ) {
    }
}
