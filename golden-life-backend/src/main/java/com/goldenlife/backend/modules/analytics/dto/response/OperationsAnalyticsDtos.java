package com.goldenlife.backend.modules.analytics.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OperationsAnalyticsDtos() {

    public record InventoryAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            BigDecimal totalStockUnits,
            BigDecimal reservedStockUnits,
            BigDecimal damagedStockUnits,
            BigDecimal availableStockUnits,
            long openAlertsCount,
            long activeReservationsCount,
            long pendingAdjustmentsCount,
            long expiringSoonBatchesCount,
            long expiredBatchesCount,
            List<AnalyticsCommonDtos.BreakdownItem> warehouseStockSummary,
            List<AnalyticsCommonDtos.BreakdownItem> movementSummary,
            List<AnalyticsCommonDtos.BreakdownItem> fastMovingVariants
    ) {
    }

    public record ProcurementAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            long totalPurchaseOrders,
            long openPurchaseOrders,
            long overduePurchaseOrders,
            BigDecimal totalProcurementSpend,
            long totalGoodsReceipts,
            long acceptedGoodsReceipts,
            long unpaidSupplierInvoicesCount,
            BigDecimal outstandingPayablesAmount,
            List<AnalyticsCommonDtos.BreakdownItem> poStatusBreakdown,
            List<AnalyticsCommonDtos.BreakdownItem> topSupplierSpend,
            List<SupplierScoreItem> supplierScores
    ) {
    }

    public record SupplierScoreItem(
            Long supplierId,
            String supplierCode,
            String legalName,
            BigDecimal averageOverallScore,
            BigDecimal averageQualityScore,
            BigDecimal averageDeliveryScore
    ) {
    }

    public record DeliveryAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            long totalAssignments,
            long deliveredAssignments,
            long pendingAssignments,
            long failedAssignments,
            BigDecimal completionRatePercent,
            long totalAttempts,
            long failedAttempts,
            List<AnalyticsCommonDtos.BreakdownItem> statusDistribution,
            List<AnalyticsCommonDtos.BreakdownItem> executiveWorkload
    ) {
    }

    public record SupportAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            long totalTickets,
            long openTickets,
            long resolvedOrClosedTickets,
            BigDecimal averageFirstResponseMinutes,
            BigDecimal averageResolutionMinutes,
            BigDecimal slaResolutionCompliancePercent,
            List<AnalyticsCommonDtos.BreakdownItem> statusDistribution,
            List<AnalyticsCommonDtos.BreakdownItem> categoryDistribution,
            List<AnalyticsCommonDtos.BreakdownItem> agentWorkload
    ) {
    }

    public record FinanceAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            BigDecimal totalIncomingTransactions,
            BigDecimal totalOutgoingTransactions,
            BigDecimal netCashFlow,
            BigDecimal totalApprovedExpenses,
            BigDecimal paidExpenses,
            BigDecimal activeBankAccountsBalance,
            long openFinancialPeriods,
            long pendingBankReconciliations,
            List<AnalyticsCommonDtos.BreakdownItem> transactionTypeBreakdown
    ) {
    }

    public record MarketingAnalyticsResponse(
            AnalyticsCommonDtos.DateRangeMetadata dateRange,
            long totalCampaigns,
            long activeCampaigns,
            BigDecimal totalCampaignBudget,
            BigDecimal totalActualSpend,
            long activePromotions,
            long appliedCouponRedemptions,
            BigDecimal totalCouponDiscountGiven,
            List<AnalyticsCommonDtos.BreakdownItem> campaignTypeBreakdown
    ) {
    }
}
