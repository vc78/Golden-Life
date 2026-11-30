package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record ProductAnalyticsResponse(
        AnalyticsCommonDtos.DateRangeMetadata dateRange,
        long totalProducts,
        long activeProducts,
        long outOfStockProducts,
        long approvedReviewsCount,
        BigDecimal averageRating,
        List<SalesAnalyticsResponse.ProductSalesRankItem> topProducts,
        List<AnalyticsCommonDtos.BreakdownItem> categoryBreakdown,
        List<AnalyticsCommonDtos.BreakdownItem> brandBreakdown
) {
}
