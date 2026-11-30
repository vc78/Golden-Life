package com.goldenlife.backend.modules.analytics.service.impl;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.dto.response.*;
import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsCommonDtos.KpiCard;
import com.goldenlife.backend.modules.analytics.dto.response.OperationsAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsDateRangeResolver;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsDateRangeResolver.ResolvedDateRange;
import com.goldenlife.backend.modules.analytics.kpi.KpiCalculationEngine;
import com.goldenlife.backend.modules.analytics.repository.AnalyticsAggregationRepository;
import com.goldenlife.backend.modules.analytics.repository.AnalyticsAggregationRepository.*;
import com.goldenlife.backend.modules.analytics.service.BusinessAnalyticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BusinessAnalyticsServiceImpl implements BusinessAnalyticsService {

    private static final BigDecimal DEFAULT_LOW_STOCK_THRESHOLD = new BigDecimal("10.000");

    private final AnalyticsAggregationRepository aggregationRepository;
    private final AnalyticsDateRangeResolver dateRangeResolver;
    private final KpiCalculationEngine kpiEngine;

    public BusinessAnalyticsServiceImpl(
            AnalyticsAggregationRepository aggregationRepository,
            AnalyticsDateRangeResolver dateRangeResolver,
            KpiCalculationEngine kpiEngine
    ) {
        this.aggregationRepository = aggregationRepository;
        this.dateRangeResolver = dateRangeResolver;
        this.kpiEngine = kpiEngine;
    }

    @Override
    public ExecutiveDashboardResponse getExecutiveDashboard(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);

        CustomerAggregates cust = aggregationRepository.fetchCustomerAggregates(range.fromTs(), range.toTs());
        OrderAggregates orders = aggregationRepository.fetchOrderAggregates(range.fromTs(), range.toTs());
        BigDecimal confirmedPayments = aggregationRepository.fetchConfirmedPaymentTotal(range.fromTs(), range.toTs());
        BigDecimal processedRefunds = aggregationRepository.fetchProcessedRefundTotal(range.fromTs(), range.toTs());
        BigDecimal netCashCollected = kpiEngine.calculateNetCashCollected(confirmedPayments, processedRefunds);
        MembershipAggregates membership = aggregationRepository.fetchMembershipAggregates(range.fromTs(), range.toTs());
        long totalProducts = aggregationRepository.countTotalProducts();
        long lowStockProducts = aggregationRepository.countLowStockProducts(DEFAULT_LOW_STOCK_THRESHOLD);
        long pendingDeliveries = aggregationRepository.countPendingDeliveriesCurrent();
        long openSupportTickets = aggregationRepository.countOpenSupportTicketsCurrent();

        List<KpiCard> cards = List.of(
                new KpiCard("GROSS_ORDER_VALUE", "Gross Order Value", orders.grossOrderValue(), "INR",
                        "SUM(orders.grand_total) excluding CANCELLED orders"),
                new KpiCard("NET_CASH_COLLECTED", "Net Cash Collected", netCashCollected, "INR",
                        "Confirmed payment collections minus processed refunds"),
                new KpiCard("AVERAGE_ORDER_VALUE", "Average Order Value",
                        kpiEngine.calculateAverageOrderValue(orders.grossOrderValue(), orders.nonCancelledOrders()),
                        "INR", "Gross Order Value / Non-cancelled order count"),
                new KpiCard("ACTIVE_MEMBERSHIPS", "Active Memberships",
                        BigDecimal.valueOf(membership.activeMemberships()), "COUNT",
                        "Active customer memberships")
        );

        return new ExecutiveDashboardResponse(
                range.toMetadata(),
                cust.totalCustomers(),
                cust.newRegistrations(),
                cust.activeCustomers(),
                orders.totalOrders(),
                orders.completedOrders(),
                orders.cancelledOrders(),
                orders.grossOrderValue(),
                confirmedPayments,
                processedRefunds,
                netCashCollected,
                "Net Cash Collected = Confirmed Payment Collections - Processed Refunds (distinct from Gross Order Value)",
                membership.activeMemberships(),
                membership.membershipRevenueCollected(),
                totalProducts,
                lowStockProducts,
                pendingDeliveries,
                openSupportTickets,
                cards
        );
    }

    @Override
    public SalesAnalyticsResponse getSalesAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            AggregationPeriod granularity,
            int topLimit
    ) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        AggregationPeriod effectiveGranularity = granularity != null ? granularity : AggregationPeriod.DAILY;
        int limit = clampLimit(topLimit);

        OrderAggregates current = aggregationRepository.fetchOrderAggregates(range.fromTs(), range.toTs());
        OrderAggregates previous = aggregationRepository.fetchOrderAggregates(range.prevFromTs(), range.prevToTs());
        BigDecimal confirmedPayments = aggregationRepository.fetchConfirmedPaymentTotal(range.fromTs(), range.toTs());
        BigDecimal processedRefunds = aggregationRepository.fetchProcessedRefundTotal(range.fromTs(), range.toTs());
        BigDecimal netCash = kpiEngine.calculateNetCashCollected(confirmedPayments, processedRefunds);
        BigDecimal aov = kpiEngine.calculateAverageOrderValue(current.grossOrderValue(), current.nonCancelledOrders());
        BigDecimal growth = kpiEngine.calculateGrowthPercentage(current.grossOrderValue(), previous.grossOrderValue());

        return new SalesAnalyticsResponse(
                range.toMetadata(),
                effectiveGranularity.name(),
                current.totalOrders(),
                current.nonCancelledOrders(),
                current.cancelledOrders(),
                current.grossOrderValue(),
                confirmedPayments,
                processedRefunds,
                netCash,
                aov,
                previous.grossOrderValue(),
                growth,
                aggregationRepository.fetchSalesTrend(
                        range.fromTs(), range.toTs(), dateRangeResolver.toMysqlDateFormat(effectiveGranularity)),
                aggregationRepository.fetchTopSellingProducts(range.fromTs(), range.toTs(), limit),
                aggregationRepository.fetchCategorySales(range.fromTs(), range.toTs())
        );
    }

    @Override
    public CustomerAnalyticsResponse getCustomerAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        CustomerAggregates cust = aggregationRepository.fetchCustomerAggregates(range.fromTs(), range.toTs());
        CustomerOrderAggregates orderAgg = aggregationRepository.fetchCustomerOrderAggregates(range.fromTs(), range.toTs());
        OrderAggregates orders = aggregationRepository.fetchOrderAggregates(range.fromTs(), range.toTs());

        BigDecimal repeatRate = kpiEngine.calculatePercentage(orderAgg.repeatCustomers(), orderAgg.orderingCustomers());
        BigDecimal avgOrdersPerCustomer = kpiEngine.calculateAverageSpend(
                BigDecimal.valueOf(orders.nonCancelledOrders()), orderAgg.orderingCustomers());
        BigDecimal avgSpend = kpiEngine.calculateAverageSpend(
                orderAgg.totalNonCancelledSpend(), orderAgg.orderingCustomers());

        return new CustomerAnalyticsResponse(
                range.toMetadata(),
                cust.totalCustomers(),
                cust.activeCustomers(),
                cust.inactiveCustomers(),
                cust.newRegistrations(),
                orderAgg.orderingCustomers(),
                orderAgg.repeatCustomers(),
                repeatRate,
                avgOrdersPerCustomer,
                avgSpend,
                aggregationRepository.fetchCustomerRegistrationTrend(range.fromTs(), range.toTs()),
                aggregationRepository.fetchCustomerOrderFrequencySegments(range.fromTs(), range.toTs())
        );
    }

    @Override
    public MembershipAnalyticsResponse getMembershipAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        MembershipAggregates mem = aggregationRepository.fetchMembershipAggregates(range.fromTs(), range.toTs());
        return new MembershipAnalyticsResponse(
                range.toMetadata(),
                mem.totalApplications(),
                mem.pendingApplications(),
                mem.rejectedApplications(),
                mem.activeMemberships(),
                mem.newActivationsInPeriod(),
                mem.membershipRevenueCollected(),
                mem.benefitUsageRequests(),
                mem.completedBenefitUsages(),
                mem.kitsDelivered(),
                mem.kitsPendingDispatch(),
                aggregationRepository.fetchMembershipPlanDistribution()
        );
    }

    @Override
    public ProductAnalyticsResponse getProductAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        int limit = clampLimit(topLimit);
        ReviewAggregate reviews = aggregationRepository.fetchProductReviewAggregate();

        return new ProductAnalyticsResponse(
                range.toMetadata(),
                aggregationRepository.countTotalProducts(),
                aggregationRepository.countActiveProducts(),
                aggregationRepository.countOutOfStockProducts(),
                reviews.approvedCount(),
                reviews.averageRating(),
                aggregationRepository.fetchTopSellingProducts(range.fromTs(), range.toTs(), limit),
                aggregationRepository.fetchCategorySales(range.fromTs(), range.toTs()),
                aggregationRepository.fetchBrandSales(range.fromTs(), range.toTs())
        );
    }

    @Override
    public InventoryAnalyticsResponse getInventoryAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        int limit = clampLimit(topLimit);
        InventoryAggregates inv = aggregationRepository.fetchInventoryAggregates();

        return new InventoryAnalyticsResponse(
                range.toMetadata(),
                inv.totalStockUnits(),
                inv.reservedStockUnits(),
                inv.damagedStockUnits(),
                inv.availableStockUnits(),
                inv.openAlertsCount(),
                inv.activeReservationsCount(),
                inv.pendingAdjustmentsCount(),
                inv.expiringSoonBatchesCount(),
                inv.expiredBatchesCount(),
                aggregationRepository.fetchWarehouseStockBreakdown(),
                aggregationRepository.fetchInventoryMovementSummary(range.fromTs(), range.toTs()),
                aggregationRepository.fetchFastMovingVariants(range.fromTs(), range.toTs(), limit)
        );
    }

    @Override
    public ProcurementAnalyticsResponse getProcurementAnalytics(LocalDate fromDate, LocalDate toDate, int topLimit) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        int limit = clampLimit(topLimit);
        ProcurementAggregates proc = aggregationRepository.fetchProcurementAggregates(range.fromDate(), range.toDate());

        return new ProcurementAnalyticsResponse(
                range.toMetadata(),
                proc.totalPurchaseOrders(),
                proc.openPurchaseOrders(),
                proc.overduePurchaseOrders(),
                proc.totalProcurementSpend(),
                proc.totalGoodsReceipts(),
                proc.acceptedGoodsReceipts(),
                proc.unpaidInvoicesCount(),
                proc.outstandingPayablesAmount(),
                aggregationRepository.fetchPoStatusBreakdown(range.fromDate(), range.toDate()),
                aggregationRepository.fetchTopSupplierSpend(range.fromDate(), range.toDate(), limit),
                aggregationRepository.fetchSupplierScores(limit)
        );
    }

    @Override
    public DeliveryAnalyticsResponse getDeliveryAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        DeliveryAggregates del = aggregationRepository.fetchDeliveryAggregates(range.fromTs(), range.toTs());
        BigDecimal completionRate = kpiEngine.calculatePercentage(del.deliveredAssignments(), del.denominatorAssignments());

        return new DeliveryAnalyticsResponse(
                range.toMetadata(),
                del.totalAssignments(),
                del.deliveredAssignments(),
                del.pendingAssignments(),
                del.failedAssignments(),
                completionRate,
                del.totalAttempts(),
                del.failedAttempts(),
                aggregationRepository.fetchDeliveryStatusDistribution(range.fromTs(), range.toTs()),
                aggregationRepository.fetchExecutiveWorkload(range.fromTs(), range.toTs())
        );
    }

    @Override
    public SupportAnalyticsResponse getSupportAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        SupportAggregates sup = aggregationRepository.fetchSupportAggregates(range.fromTs(), range.toTs());
        BigDecimal slaCompliance = kpiEngine.calculatePercentage(sup.slaCompliantTickets(), sup.slaEvaluatedTickets());

        return new SupportAnalyticsResponse(
                range.toMetadata(),
                sup.totalTickets(),
                sup.openTickets(),
                sup.resolvedOrClosedTickets(),
                sup.averageFirstResponseMinutes(),
                sup.averageResolutionMinutes(),
                slaCompliance,
                aggregationRepository.fetchSupportStatusDistribution(range.fromTs(), range.toTs()),
                aggregationRepository.fetchSupportCategoryDistribution(range.fromTs(), range.toTs()),
                aggregationRepository.fetchSupportAgentWorkload(range.fromTs(), range.toTs())
        );
    }

    @Override
    public FinanceAnalyticsResponse getFinanceAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        FinanceAggregates fin = aggregationRepository.fetchFinanceAggregates(range.fromTs(), range.toTs());
        BigDecimal netCashFlow = kpiEngine.scaleMoney(fin.totalIncoming().subtract(fin.totalOutgoing()));

        return new FinanceAnalyticsResponse(
                range.toMetadata(),
                fin.totalIncoming(),
                fin.totalOutgoing(),
                netCashFlow,
                fin.totalApprovedExpenses(),
                fin.paidExpenses(),
                fin.activeBankBalance(),
                fin.openFinancialPeriods(),
                fin.pendingReconciliations(),
                aggregationRepository.fetchFinanceTransactionTypeBreakdown(range.fromTs(), range.toTs())
        );
    }

    @Override
    public MarketingAnalyticsResponse getMarketingAnalytics(LocalDate fromDate, LocalDate toDate) {
        ResolvedDateRange range = dateRangeResolver.resolve(fromDate, toDate);
        MarketingAggregates mkt = aggregationRepository.fetchMarketingAggregates(range.fromTs(), range.toTs());

        return new MarketingAnalyticsResponse(
                range.toMetadata(),
                mkt.totalCampaigns(),
                mkt.activeCampaigns(),
                mkt.totalBudget(),
                mkt.totalActualSpend(),
                mkt.activePromotions(),
                mkt.appliedCouponRedemptions(),
                mkt.totalCouponDiscount(),
                aggregationRepository.fetchCampaignTypeBreakdown()
        );
    }

    private int clampLimit(int requested) {
        if (requested <= 0) {
            return AnalyticsConstants.DEFAULT_TOP_LIMIT;
        }
        return Math.min(requested, AnalyticsConstants.MAX_PAGE_SIZE);
    }
}
