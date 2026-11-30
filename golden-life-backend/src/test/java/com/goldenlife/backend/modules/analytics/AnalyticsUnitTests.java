package com.goldenlife.backend.modules.analytics;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.controller.AnalyticsController;
import com.goldenlife.backend.modules.analytics.dto.request.ExecuteReportRequest;
import com.goldenlife.backend.modules.analytics.dto.request.KpiCalculationRequest;
import com.goldenlife.backend.modules.analytics.dto.response.*;
import com.goldenlife.backend.modules.analytics.dto.response.GovernanceAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.dto.response.OperationsAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.entity.*;
import com.goldenlife.backend.modules.analytics.enums.*;
import com.goldenlife.backend.modules.analytics.exception.AnalyticsAuthorizationException;
import com.goldenlife.backend.modules.analytics.exception.InvalidAnalyticsFilterException;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsDateRangeResolver;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsSecurityService;
import com.goldenlife.backend.modules.analytics.kpi.KpiCalculationEngine;
import com.goldenlife.backend.modules.analytics.kpi.KpiFormulaCatalog;
import com.goldenlife.backend.modules.analytics.mapper.AnalyticsMapper;
import com.goldenlife.backend.modules.analytics.repository.*;
import com.goldenlife.backend.modules.analytics.repository.AnalyticsAggregationRepository.*;
import com.goldenlife.backend.modules.analytics.service.impl.BusinessAnalyticsServiceImpl;
import com.goldenlife.backend.modules.analytics.service.impl.KpiAndReportGovernanceServiceImpl;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsUnitTests {

    @Mock
    private AnalyticsAggregationRepository aggregationRepository;
    @Mock
    private KpiDefinitionRepository kpiDefinitionRepository;
    @Mock
    private KpiMeasurementRepository kpiMeasurementRepository;
    @Mock
    private DashboardDefinitionRepository dashboardRepository;
    @Mock
    private DashboardWidgetRepository widgetRepository;
    @Mock
    private ReportDefinitionRepository reportDefinitionRepository;
    @Mock
    private ReportExecutionLogRepository executionLogRepository;
    @Mock
    private AuthorizationEvaluationService authz;
    @Mock
    private SecurityContextUserResolver userResolver;

    private AnalyticsDateRangeResolver dateRangeResolver;
    private KpiCalculationEngine kpiEngine;
    private KpiFormulaCatalog formulaCatalog;
    private AnalyticsMapper mapper;
    private BusinessAnalyticsServiceImpl analyticsService;
    private KpiAndReportGovernanceServiceImpl governanceService;
    private AnalyticsSecurityService securityService;

    @BeforeEach
    void setUp() {
        dateRangeResolver = new AnalyticsDateRangeResolver();
        kpiEngine = new KpiCalculationEngine();
        formulaCatalog = new KpiFormulaCatalog();
        mapper = new AnalyticsMapper();
        analyticsService = new BusinessAnalyticsServiceImpl(aggregationRepository, dateRangeResolver, kpiEngine);
        governanceService = new KpiAndReportGovernanceServiceImpl(
                kpiDefinitionRepository, kpiMeasurementRepository, dashboardRepository,
                widgetRepository, reportDefinitionRepository, executionLogRepository,
                aggregationRepository, dateRangeResolver, kpiEngine, formulaCatalog, mapper
        );
        securityService = new AnalyticsSecurityService(authz, userResolver);
    }

    @Test
    @DisplayName("KPI calculation engine handles net cash, AOV, growth, zero denominators, and nulls safely")
    void kpiEngineBoundaryAndFormulaChecks() {
        assertEquals(new BigDecimal("850.25"),
                kpiEngine.calculateNetCashCollected(new BigDecimal("1000.50"), new BigDecimal("150.25")));
        assertEquals(new BigDecimal("0.00"),
                kpiEngine.calculateNetCashCollected(null, null));

        assertEquals(new BigDecimal("333.33"),
                kpiEngine.calculateAverageOrderValue(new BigDecimal("1000.00"), 3L));
        assertEquals(new BigDecimal("0.00"),
                kpiEngine.calculateAverageOrderValue(new BigDecimal("1000.00"), 0L));

        assertEquals(new BigDecimal("50.00"),
                kpiEngine.calculateGrowthPercentage(new BigDecimal("150.00"), new BigDecimal("100.00")));
        assertNull(kpiEngine.calculateGrowthPercentage(new BigDecimal("150.00"), BigDecimal.ZERO));

        assertEquals(new BigDecimal("80.00"), kpiEngine.calculatePercentage(4L, 5L));
        assertEquals(new BigDecimal("0.00"), kpiEngine.calculatePercentage(4L, 0L));
    }

    @Test
    @DisplayName("Date range resolver validates invalid ranges and calculates equal previous comparison window")
    void dateRangeValidationAndPreviousPeriod() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 10);
        var resolved = dateRangeResolver.resolve(from, to);

        assertEquals(from, resolved.fromDate());
        assertEquals(to, resolved.toDate());
        assertEquals(LocalDate.of(2026, 10, 22), resolved.prevFromDate());
        assertEquals(LocalDate.of(2026, 10, 31), resolved.prevToDate());

        assertThrows(InvalidAnalyticsFilterException.class,
                () -> dateRangeResolver.resolve(LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 10)));
    }

    @Test
    @DisplayName("Executive dashboard and sales analytics distinguish gross order value, payments, refunds, and net cash")
    void executiveDashboardAndSalesConsistency() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);

        when(aggregationRepository.fetchCustomerAggregates(any(), any()))
                .thenReturn(new CustomerAggregates(120L, 110L, 10L, 15L));
        when(aggregationRepository.fetchOrderAggregates(any(), any()))
                .thenReturn(new OrderAggregates(50L, 45L, 40L, 5L, new BigDecimal("45000.00")))
                .thenReturn(new OrderAggregates(40L, 36L, 32L, 4L, new BigDecimal("36000.00")));
        when(aggregationRepository.fetchConfirmedPaymentTotal(any(), any()))
                .thenReturn(new BigDecimal("42000.00"));
        when(aggregationRepository.fetchProcessedRefundTotal(any(), any()))
                .thenReturn(new BigDecimal("2000.00"));
        when(aggregationRepository.fetchMembershipAggregates(any(), any()))
                .thenReturn(new MembershipAggregates(30L, 4L, 2L, 25L, 6L,
                        new BigDecimal("12500.00"), 12L, 10L, 20L, 5L));
        when(aggregationRepository.countTotalProducts()).thenReturn(85L);
        when(aggregationRepository.countLowStockProducts(any())).thenReturn(7L);
        when(aggregationRepository.countPendingDeliveriesCurrent()).thenReturn(9L);
        when(aggregationRepository.countOpenSupportTicketsCurrent()).thenReturn(3L);

        ExecutiveDashboardResponse exec = analyticsService.getExecutiveDashboard(from, to);
        assertEquals(120L, exec.totalCustomers());
        assertEquals(new BigDecimal("45000.00"), exec.grossOrderValue());
        assertEquals(new BigDecimal("42000.00"), exec.confirmedPaymentTotal());
        assertEquals(new BigDecimal("2000.00"), exec.processedRefundTotal());
        assertEquals(new BigDecimal("40000.00"), exec.netCashCollected());
        assertEquals(25L, exec.activeMemberships());
        assertEquals(7L, exec.lowStockProductsCount());

        when(aggregationRepository.fetchOrderAggregates(any(), any()))
                .thenReturn(new OrderAggregates(50L, 45L, 40L, 5L, new BigDecimal("45000.00")))
                .thenReturn(new OrderAggregates(40L, 36L, 32L, 4L, new BigDecimal("36000.00")));
        when(aggregationRepository.fetchSalesTrend(any(), any(), eq("%Y-%m-%d"))).thenReturn(List.of());
        when(aggregationRepository.fetchTopSellingProducts(any(), any(), eq(10))).thenReturn(List.of());
        when(aggregationRepository.fetchCategorySales(any(), any())).thenReturn(List.of());

        SalesAnalyticsResponse sales = analyticsService.getSalesAnalytics(from, to, AggregationPeriod.DAILY, 10);
        assertEquals(new BigDecimal("1000.00"), sales.averageOrderValue());
        assertEquals(new BigDecimal("25.00"), sales.grossOrderGrowthPercent());
        assertEquals(new BigDecimal("40000.00"), sales.netCashCollected());
    }

    @Test
    @DisplayName("Customer, inventory, delivery, support SLA, and finance analytics aggregate empty and populated datasets")
    void domainAnalyticsAggregations() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 30);

        when(aggregationRepository.fetchCustomerAggregates(any(), any()))
                .thenReturn(new CustomerAggregates(0L, 0L, 0L, 0L));
        when(aggregationRepository.fetchCustomerOrderAggregates(any(), any()))
                .thenReturn(new CustomerOrderAggregates(0L, 0L, BigDecimal.ZERO));
        when(aggregationRepository.fetchOrderAggregates(any(), any()))
                .thenReturn(new OrderAggregates(0L, 0L, 0L, 0L, BigDecimal.ZERO));
        when(aggregationRepository.fetchCustomerRegistrationTrend(any(), any())).thenReturn(List.of());
        when(aggregationRepository.fetchCustomerOrderFrequencySegments(any(), any())).thenReturn(List.of());

        CustomerAnalyticsResponse emptyCust = analyticsService.getCustomerAnalytics(from, to);
        assertEquals(new BigDecimal("0.00"), emptyCust.repeatCustomerRatePercent());
        assertEquals(new BigDecimal("0.00"), emptyCust.averageCustomerSpend());

        when(aggregationRepository.fetchDeliveryAggregates(any(), any()))
                .thenReturn(new DeliveryAggregates(20L, 16L, 2L, 2L, 20L, 24L, 4L));
        when(aggregationRepository.fetchDeliveryStatusDistribution(any(), any())).thenReturn(List.of());
        when(aggregationRepository.fetchExecutiveWorkload(any(), any())).thenReturn(List.of());

        DeliveryAnalyticsResponse delivery = analyticsService.getDeliveryAnalytics(from, to);
        assertEquals(new BigDecimal("80.00"), delivery.completionRatePercent());

        when(aggregationRepository.fetchSupportAggregates(any(), any()))
                .thenReturn(new SupportAggregates(10L, 2L, 8L, new BigDecimal("15.50"),
                        new BigDecimal("120.00"), 8L, 6L));
        when(aggregationRepository.fetchSupportStatusDistribution(any(), any())).thenReturn(List.of());
        when(aggregationRepository.fetchSupportCategoryDistribution(any(), any())).thenReturn(List.of());
        when(aggregationRepository.fetchSupportAgentWorkload(any(), any())).thenReturn(List.of());

        SupportAnalyticsResponse support = analyticsService.getSupportAnalytics(from, to);
        assertEquals(new BigDecimal("75.00"), support.slaResolutionCompliancePercent());

        when(aggregationRepository.fetchFinanceAggregates(any(), any()))
                .thenReturn(new FinanceAggregates(
                        new BigDecimal("100000.00"), new BigDecimal("35000.00"),
                        new BigDecimal("20000.00"), new BigDecimal("18000.00"),
                        new BigDecimal("250000.00"), 1L, 0L));
        when(aggregationRepository.fetchFinanceTransactionTypeBreakdown(any(), any())).thenReturn(List.of());

        FinanceAnalyticsResponse finance = analyticsService.getFinanceAnalytics(from, to);
        assertEquals(new BigDecimal("65000.00"), finance.netCashFlow());
        assertEquals(new BigDecimal("250000.00"), finance.activeBankAccountsBalance());
    }

    @Test
    @DisplayName("KPI calculation persists measurement with achievement and paginated lookup works")
    void kpiPersistenceAndReportExecution() {
        KpiDefinition def = new KpiDefinition();
        ReflectionTestUtils.setField(def, "kpiId", 1L);
        def.setKpiCode("AVERAGE_ORDER_VALUE");
        def.setKpiName("Average Order Value");
        def.setKpiCategory(KpiCategory.ORDERS);
        def.setMeasurementUnit(MeasurementUnit.CURRENCY);
        def.setTargetValue(new BigDecimal("1000.0000"));
        def.setAggregationPeriod(AggregationPeriod.MONTHLY);
        def.setKpiStatus(KpiStatus.ACTIVE);

        when(kpiDefinitionRepository.findByKpiCodeIgnoreCase("AVERAGE_ORDER_VALUE")).thenReturn(Optional.of(def));
        when(aggregationRepository.fetchOrderAggregates(any(), any()))
                .thenReturn(new OrderAggregates(10L, 10L, 10L, 0L, new BigDecimal("12000.00")))
                .thenReturn(new OrderAggregates(10L, 10L, 10L, 0L, new BigDecimal("10000.00")));
        when(kpiMeasurementRepository.findByKpiDefinition_KpiIdAndMeasurementPeriodAndPeriodStartDateAndPeriodEndDate(
                eq(1L), eq(AggregationPeriod.MONTHLY), any(), any())).thenReturn(Optional.empty());
        when(kpiMeasurementRepository.save(any(KpiMeasurement.class))).thenAnswer(inv -> {
            KpiMeasurement m = inv.getArgument(0);
            ReflectionTestUtils.setField(m, "kpiMeasurementId", 55L);
            return m;
        });

        KpiMeasurementResponse saved = governanceService.calculateAndRecordKpi(
                new KpiCalculationRequest("AVERAGE_ORDER_VALUE", AggregationPeriod.MONTHLY,
                        LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));

        assertEquals(new BigDecimal("1200.0000"), saved.actualValue());
        assertEquals(new BigDecimal("120.0000"), saved.achievementPercentage());
        assertEquals(KpiCalculationStatus.CALCULATED, saved.calculationStatus());

        when(kpiMeasurementRepository.searchMeasurements(isNull(), isNull(), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));
        AnalyticsPagedResponse<KpiMeasurementResponse> page =
                governanceService.searchKpiMeasurements(null, null, PageRequest.of(0, 20));
        assertEquals(0, page.totalElements());

        ReportCategory cat = new ReportCategory();
        cat.setCategoryName("Sales");
        ReportDefinition reportDef = new ReportDefinition();
        ReflectionTestUtils.setField(reportDef, "reportId", 10L);
        reportDef.setReportCode("SALES_SUMMARY");
        reportDef.setReportName("Sales Summary");
        reportDef.setReportCategory(cat);
        reportDef.setReportStatus(ReportDefinitionStatus.ACTIVE);

        User actor = new User();
        ReflectionTestUtils.setField(actor, "userId", 1L);
        when(reportDefinitionRepository.findByReportCodeIgnoreCase("SALES_SUMMARY"))
                .thenReturn(Optional.of(reportDef));
        when(executionLogRepository.save(any(ReportExecutionLog.class))).thenAnswer(inv -> {
            ReportExecutionLog l = inv.getArgument(0);
            ReflectionTestUtils.setField(l, "reportExecutionId", 99L);
            return l;
        });

        ReportExecutionResponse execRes = governanceService.executeReport(
                "SALES_SUMMARY",
                new ExecuteReportRequest(ReportOutputFormat.JSON, LocalDate.of(2026, 11, 1),
                        LocalDate.of(2026, 11, 30), null),
                actor
        );
        assertEquals(ReportExecutionStatus.COMPLETED, execRes.executionStatus());
        assertTrue(execRes.executionReference().startsWith(AnalyticsConstants.EXECUTION_REF_PREFIX));
    }

    @Test
    @DisplayName("Security service rejects customers and non-finance users from internal and finance analytics")
    void analyticsSecurityEnforcement() {
        Authentication customerAuth = mock(Authentication.class);
        User customer = new User();
        ReflectionTestUtils.setField(customer, "userId", 99L);
        when(userResolver.requireActiveAuthenticatedUser(customerAuth)).thenReturn(customer);
        when(authz.hasPermission(eq(customerAuth), anyString())).thenReturn(false);
        when(authz.hasAnyRole(eq(customerAuth), any(String[].class))).thenReturn(false);

        assertThrows(AnalyticsAuthorizationException.class,
                () -> securityService.requireBusinessAnalyticsRead(customerAuth));
        assertThrows(AnalyticsAuthorizationException.class,
                () -> securityService.requireFinanceAnalyticsRead(customerAuth));
        assertThrows(AnalyticsAuthorizationException.class,
                () -> securityService.requireAnalyticsExecution(customerAuth));

        AnalyticsController controller = new AnalyticsController(analyticsService, governanceService, securityService);
        assertThrows(AnalyticsAuthorizationException.class,
                () -> controller.getFinanceAnalytics(customerAuth, null, null));
    }
}
