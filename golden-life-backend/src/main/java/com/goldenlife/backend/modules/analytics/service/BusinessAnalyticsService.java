package com.goldenlife.backend.modules.analytics.service;

import com.goldenlife.backend.modules.analytics.dto.response.*;
import com.goldenlife.backend.modules.analytics.dto.response.OperationsAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;

import java.time.LocalDate;

public interface BusinessAnalyticsService {

    ExecutiveDashboardResponse getExecutiveDashboard(LocalDate fromDate, LocalDate toDate);

    SalesAnalyticsResponse getSalesAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            AggregationPeriod granularity,
            int topLimit
    );

    CustomerAnalyticsResponse getCustomerAnalytics(LocalDate fromDate, LocalDate toDate);

    MembershipAnalyticsResponse getMembershipAnalytics(LocalDate fromDate, LocalDate toDate);

    ProductAnalyticsResponse getProductAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit);

    InventoryAnalyticsResponse getInventoryAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit);

    ProcurementAnalyticsResponse getProcurementAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit);

    DeliveryAnalyticsResponse getDeliveryAnalytics(LocalDate fromDate, LocalDate toDate);

    SupportAnalyticsResponse getSupportAnalytics(LocalDate fromDate, LocalDate toDate);

    FinanceAnalyticsResponse getFinanceAnalytics(LocalDate fromDate, LocalDate toDate);

    MarketingAnalyticsResponse getMarketingAnalytics(LocalDate fromDate, LocalDate toDate);
}
