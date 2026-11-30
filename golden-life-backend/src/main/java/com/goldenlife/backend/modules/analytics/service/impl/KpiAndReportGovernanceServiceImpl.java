package com.goldenlife.backend.modules.analytics.service.impl;

import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.dto.request.ExecuteReportRequest;
import com.goldenlife.backend.modules.analytics.dto.request.KpiCalculationRequest;
import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsPagedResponse;
import com.goldenlife.backend.modules.analytics.dto.response.GovernanceAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.entity.*;
import com.goldenlife.backend.modules.analytics.enums.*;
import com.goldenlife.backend.modules.analytics.exception.AnalyticsResourceNotFoundException;
import com.goldenlife.backend.modules.analytics.exception.InvalidAnalyticsFilterException;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsDateRangeResolver;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsDateRangeResolver.ResolvedDateRange;
import com.goldenlife.backend.modules.analytics.kpi.KpiCalculationEngine;
import com.goldenlife.backend.modules.analytics.kpi.KpiFormulaCatalog;
import com.goldenlife.backend.modules.analytics.kpi.KpiFormulaCatalog.KpiSpecification;
import com.goldenlife.backend.modules.analytics.mapper.AnalyticsMapper;
import com.goldenlife.backend.modules.analytics.repository.*;
import com.goldenlife.backend.modules.analytics.repository.AnalyticsAggregationRepository.*;
import com.goldenlife.backend.modules.analytics.service.KpiAndReportGovernanceService;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;

@Service
public class KpiAndReportGovernanceServiceImpl implements KpiAndReportGovernanceService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of().withUpperCase();
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final KpiDefinitionRepository kpiDefinitionRepository;
    private final KpiMeasurementRepository kpiMeasurementRepository;
    private final DashboardDefinitionRepository dashboardRepository;
    private final DashboardWidgetRepository widgetRepository;
    private final ReportDefinitionRepository reportDefinitionRepository;
    private final ReportExecutionLogRepository executionLogRepository;
    private final AnalyticsAggregationRepository aggregationRepository;
    private final AnalyticsDateRangeResolver dateRangeResolver;
    private final KpiCalculationEngine kpiEngine;
    private final KpiFormulaCatalog formulaCatalog;
    private final AnalyticsMapper mapper;

    public KpiAndReportGovernanceServiceImpl(
            KpiDefinitionRepository kpiDefinitionRepository,
            KpiMeasurementRepository kpiMeasurementRepository,
            DashboardDefinitionRepository dashboardRepository,
            DashboardWidgetRepository widgetRepository,
            ReportDefinitionRepository reportDefinitionRepository,
            ReportExecutionLogRepository executionLogRepository,
            AnalyticsAggregationRepository aggregationRepository,
            AnalyticsDateRangeResolver dateRangeResolver,
            KpiCalculationEngine kpiEngine,
            KpiFormulaCatalog formulaCatalog,
            AnalyticsMapper mapper
    ) {
        this.kpiDefinitionRepository = kpiDefinitionRepository;
        this.kpiMeasurementRepository = kpiMeasurementRepository;
        this.dashboardRepository = dashboardRepository;
        this.widgetRepository = widgetRepository;
        this.reportDefinitionRepository = reportDefinitionRepository;
        this.executionLogRepository = executionLogRepository;
        this.aggregationRepository = aggregationRepository;
        this.dateRangeResolver = dateRangeResolver;
        this.kpiEngine = kpiEngine;
        this.formulaCatalog = formulaCatalog;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<KpiSpecification> listKpiSpecifications() {
        return formulaCatalog.getAllSpecifications();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KpiDefinitionResponse> listActiveKpiDefinitions() {
        return kpiDefinitionRepository.findByKpiStatusOrderByKpiCategoryAscKpiCodeAsc(KpiStatus.ACTIVE)
                .stream()
                .map(mapper::toKpiDefinitionResponse)
                .toList();
    }

    @Override
    @Transactional
    public KpiMeasurementResponse calculateAndRecordKpi(KpiCalculationRequest request) {
        ResolvedDateRange range = dateRangeResolver.resolve(request.startDate(), request.endDate());
        KpiDefinition def = kpiDefinitionRepository.findByKpiCodeIgnoreCase(request.kpiCode().trim())
                .orElseThrow(() -> new AnalyticsResourceNotFoundException(
                        "KPI definition not found for code: " + request.kpiCode()
                ));

        BigDecimal actualValue = kpiEngine.scaleKpi(evaluateKpiValue(def.getKpiCode(), range.fromTs(), range.toTs()));
        BigDecimal previousValue = kpiEngine.scaleKpi(
                evaluateKpiValue(def.getKpiCode(), range.prevFromTs(), range.prevToTs()));
        BigDecimal achievement = kpiEngine.calculateAchievementPercentage(actualValue, def.getTargetValue());

        KpiMeasurement measurement = kpiMeasurementRepository
                .findByKpiDefinition_KpiIdAndMeasurementPeriodAndPeriodStartDateAndPeriodEndDate(
                        def.getKpiId(), request.period(), range.fromDate(), range.toDate())
                .orElseGet(KpiMeasurement::new);

        measurement.setKpiDefinition(def);
        measurement.setMeasurementPeriod(request.period());
        measurement.setPeriodStartDate(range.fromDate());
        measurement.setPeriodEndDate(range.toDate());
        measurement.setActualValue(actualValue);
        measurement.setTargetValue(def.getTargetValue());
        measurement.setPreviousPeriodValue(previousValue);
        measurement.setAchievementPercentage(achievement);
        measurement.setCalculationStatus(KpiCalculationStatus.CALCULATED);
        measurement.setCalculatedAt(LocalDateTime.now());
        measurement.setCalculationNotes("Calculated by Analytics KPI engine");

        return mapper.toKpiMeasurementResponse(kpiMeasurementRepository.save(measurement));
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsPagedResponse<KpiMeasurementResponse> searchKpiMeasurements(
            String kpiCode,
            AggregationPeriod period,
            Pageable pageable
    ) {
        String cleanCode = (kpiCode != null && !kpiCode.isBlank()) ? kpiCode.trim() : null;
        Page<KpiMeasurementResponse> page = kpiMeasurementRepository
                .searchMeasurements(cleanCode, period, pageable)
                .map(mapper::toKpiMeasurementResponse);
        return AnalyticsPagedResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DashboardResponse> listActiveDashboards() {
        return dashboardRepository.findByDashboardStatusOrderByDashboardIdAsc(DashboardStatus.ACTIVE)
                .stream()
                .map(d -> mapper.toDashboardResponse(
                        d, widgetRepository.findActiveWidgetsByDashboardId(d.getDashboardId(), WidgetStatus.ACTIVE)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardByCode(String dashboardCode) {
        DashboardDefinition dashboard = dashboardRepository.findByDashboardCodeIgnoreCase(dashboardCode.trim())
                .orElseThrow(() -> new AnalyticsResourceNotFoundException(
                        "Dashboard not found: " + dashboardCode
                ));
        List<DashboardWidget> widgets = widgetRepository.findActiveWidgetsByDashboardId(
                dashboard.getDashboardId(), WidgetStatus.ACTIVE);
        return mapper.toDashboardResponse(dashboard, widgets);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportDefinitionResponse> listActiveReports() {
        return reportDefinitionRepository.findByReportStatusOrderByReportIdAsc(ReportDefinitionStatus.ACTIVE)
                .stream()
                .map(mapper::toReportDefinitionResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReportExecutionResponse executeReport(
            String reportCode,
            ExecuteReportRequest request,
            User executedBy
    ) {
        ReportDefinition def = reportDefinitionRepository.findByReportCodeIgnoreCase(reportCode.trim())
                .orElseThrow(() -> new AnalyticsResourceNotFoundException(
                        "Report definition not found: " + reportCode
                ));
        if (def.getReportStatus() != ReportDefinitionStatus.ACTIVE) {
            throw new InvalidAnalyticsFilterException(
                    "Report " + def.getReportCode() + " is not active (status=" + def.getReportStatus() + ")"
            );
        }
        dateRangeResolver.resolve(request.fromDate(), request.toDate());

        LocalDateTime startedAt = LocalDateTime.now();
        ReportExecutionLog log = new ReportExecutionLog();
        log.setReportDefinition(def);
        log.setExecutionReference(nextExecutionReference());
        log.setExecutedBy(executedBy);
        log.setExecutionType(ReportExecutionType.MANUAL);
        log.setFilterParameters(request.filterParametersJson());
        log.setOutputFormat(request.outputFormat());
        log.setStartedAt(startedAt);
        LocalDateTime completedAt = LocalDateTime.now();
        log.setCompletedAt(completedAt);
        log.setExecutionDurationSeconds((int) Math.max(0, Duration.between(startedAt, completedAt).getSeconds()));
        log.setExecutionStatus(ReportExecutionStatus.COMPLETED);

        return mapper.toReportExecutionResponse(executionLogRepository.save(log));
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsPagedResponse<ReportExecutionResponse> searchReportExecutions(Long reportId, Pageable pageable) {
        Page<ReportExecutionResponse> page = executionLogRepository.searchExecutionLogs(reportId, pageable)
                .map(mapper::toReportExecutionResponse);
        return AnalyticsPagedResponse.from(page);
    }

    private BigDecimal evaluateKpiValue(String kpiCode, LocalDateTime fromTs, LocalDateTime toTs) {
        return switch (kpiCode.toUpperCase()) {
            case "GROSS_ORDER_VALUE" -> aggregationRepository.fetchOrderAggregates(fromTs, toTs).grossOrderValue();
            case "CONFIRMED_PAYMENT_COLLECTIONS" -> aggregationRepository.fetchConfirmedPaymentTotal(fromTs, toTs);
            case "PROCESSED_REFUNDS" -> aggregationRepository.fetchProcessedRefundTotal(fromTs, toTs);
            case "NET_CASH_COLLECTED" -> kpiEngine.calculateNetCashCollected(
                    aggregationRepository.fetchConfirmedPaymentTotal(fromTs, toTs),
                    aggregationRepository.fetchProcessedRefundTotal(fromTs, toTs));
            case "AVERAGE_ORDER_VALUE" -> {
                OrderAggregates o = aggregationRepository.fetchOrderAggregates(fromTs, toTs);
                yield kpiEngine.calculateAverageOrderValue(o.grossOrderValue(), o.nonCancelledOrders());
            }
            case "ACTIVE_MEMBERSHIPS" -> BigDecimal.valueOf(
                    aggregationRepository.fetchMembershipAggregates(fromTs, toTs).activeMemberships());
            case "MEMBERSHIP_REVENUE" ->
                    aggregationRepository.fetchMembershipAggregates(fromTs, toTs).membershipRevenueCollected();
            case "DELIVERY_COMPLETION_RATE" -> {
                DeliveryAggregates d = aggregationRepository.fetchDeliveryAggregates(fromTs, toTs);
                yield kpiEngine.calculatePercentage(d.deliveredAssignments(), d.denominatorAssignments());
            }
            case "SUPPORT_SLA_RESOLUTION_RATE" -> {
                SupportAggregates s = aggregationRepository.fetchSupportAggregates(fromTs, toTs);
                yield kpiEngine.calculatePercentage(s.slaCompliantTickets(), s.slaEvaluatedTickets());
            }
            case "FINANCE_NET_CASH_FLOW" -> {
                FinanceAggregates f = aggregationRepository.fetchFinanceAggregates(fromTs, toTs);
                yield f.totalIncoming().subtract(f.totalOutgoing());
            }
            default -> throw new InvalidAnalyticsFilterException(
                    "Unsupported automated KPI calculation code: " + kpiCode
            );
        };
    }

    private String nextExecutionReference() {
        byte[] bytes = new byte[4];
        RANDOM.nextBytes(bytes);
        return AnalyticsConstants.EXECUTION_REF_PREFIX + LocalDateTime.now().format(TS_FMT)
                + "-" + HEX.formatHex(bytes);
    }
}
