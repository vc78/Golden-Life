package com.goldenlife.backend.modules.analytics.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.analytics.constants.AnalyticsConstants;
import com.goldenlife.backend.modules.analytics.dto.request.ExecuteReportRequest;
import com.goldenlife.backend.modules.analytics.dto.request.KpiCalculationRequest;
import com.goldenlife.backend.modules.analytics.dto.response.*;
import com.goldenlife.backend.modules.analytics.dto.response.GovernanceAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.dto.response.OperationsAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.kpi.AnalyticsSecurityService;
import com.goldenlife.backend.modules.analytics.kpi.KpiFormulaCatalog.KpiSpecification;
import com.goldenlife.backend.modules.analytics.service.BusinessAnalyticsService;
import com.goldenlife.backend.modules.analytics.service.KpiAndReportGovernanceService;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_ADMIN','AUDITOR','ORDER_MANAGER','INVENTORY_MANAGER','PROCUREMENT_MANAGER','DELIVERY_MANAGER','MARKETING_MANAGER','SERVICE_COORDINATOR') or hasAnyAuthority('REPORT_VIEW','REPORT_EXPORT','FINANCE_VIEW','FINANCE_MANAGE')")
public class AnalyticsController {

    private final BusinessAnalyticsService analyticsService;
    private final KpiAndReportGovernanceService governanceService;
    private final AnalyticsSecurityService securityService;

    public AnalyticsController(
            BusinessAnalyticsService analyticsService,
            KpiAndReportGovernanceService governanceService,
            AnalyticsSecurityService securityService
    ) {
        this.analyticsService = analyticsService;
        this.governanceService = governanceService;
        this.securityService = securityService;
    }

    @GetMapping("/executive-dashboard")
    public ResponseEntity<ApiResponse<ExecutiveDashboardResponse>> getExecutiveDashboard(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getExecutiveDashboard(fromDate, toDate)));
    }

    @GetMapping("/sales")
    public ResponseEntity<ApiResponse<SalesAnalyticsResponse>> getSalesAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "DAILY") AggregationPeriod granularity,
            @RequestParam(defaultValue = "10") int topLimit
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getSalesAnalytics(fromDate, toDate, granularity, topLimit)
        ));
    }

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<CustomerAnalyticsResponse>> getCustomerAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getCustomerAnalytics(fromDate, toDate)));
    }

    @GetMapping("/memberships")
    public ResponseEntity<ApiResponse<MembershipAnalyticsResponse>> getMembershipAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getMembershipAnalytics(fromDate, toDate)));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<ProductAnalyticsResponse>> getProductAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "10") int topLimit
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getProductAnalytics(fromDate, toDate, topLimit)
        ));
    }

    @GetMapping("/inventory")
    public ResponseEntity<ApiResponse<InventoryAnalyticsResponse>> getInventoryAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "10") int topLimit
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getInventoryAnalytics(fromDate, toDate, topLimit)
        ));
    }

    @GetMapping("/procurement")
    public ResponseEntity<ApiResponse<ProcurementAnalyticsResponse>> getProcurementAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "10") int topLimit
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getProcurementAnalytics(fromDate, toDate, topLimit)
        ));
    }

    @GetMapping("/delivery")
    public ResponseEntity<ApiResponse<DeliveryAnalyticsResponse>> getDeliveryAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getDeliveryAnalytics(fromDate, toDate)));
    }

    @GetMapping("/support")
    public ResponseEntity<ApiResponse<SupportAnalyticsResponse>> getSupportAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getSupportAnalytics(fromDate, toDate)));
    }

    @GetMapping("/finance")
    public ResponseEntity<ApiResponse<FinanceAnalyticsResponse>> getFinanceAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireFinanceAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getFinanceAnalytics(fromDate, toDate)));
    }

    @GetMapping("/marketing")
    public ResponseEntity<ApiResponse<MarketingAnalyticsResponse>> getMarketingAnalytics(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getMarketingAnalytics(fromDate, toDate)));
    }

    // ==================== KPI Governance, Dashboards & Reports ====================

    @GetMapping("/kpis/specifications")
    public ResponseEntity<ApiResponse<List<KpiSpecification>>> listKpiSpecifications(Authentication authentication) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(governanceService.listKpiSpecifications()));
    }

    @GetMapping("/kpis/definitions")
    public ResponseEntity<ApiResponse<List<KpiDefinitionResponse>>> listActiveKpiDefinitions(
            Authentication authentication
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(governanceService.listActiveKpiDefinitions()));
    }

    @PostMapping("/kpis/calculate")
    public ResponseEntity<ApiResponse<KpiMeasurementResponse>> calculateKpi(
            Authentication authentication,
            @Valid @RequestBody KpiCalculationRequest request
    ) {
        securityService.requireAnalyticsExecution(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "KPI measurement calculated and persisted",
                governanceService.calculateAndRecordKpi(request)
        ));
    }

    @GetMapping("/kpis/measurements")
    public ResponseEntity<ApiResponse<AnalyticsPagedResponse<KpiMeasurementResponse>>> searchKpiMeasurements(
            Authentication authentication,
            @RequestParam(required = false) String kpiCode,
            @RequestParam(required = false) AggregationPeriod period,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "periodEndDate"));
        return ResponseEntity.ok(ApiResponse.success(
                governanceService.searchKpiMeasurements(kpiCode, period, pageable)
        ));
    }

    @GetMapping("/dashboards")
    public ResponseEntity<ApiResponse<List<DashboardResponse>>> listDashboards(Authentication authentication) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(governanceService.listActiveDashboards()));
    }

    @GetMapping("/dashboards/{dashboardCode}")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardByCode(
            Authentication authentication,
            @PathVariable String dashboardCode
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(governanceService.getDashboardByCode(dashboardCode)));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<List<ReportDefinitionResponse>>> listReports(Authentication authentication) {
        securityService.requireBusinessAnalyticsRead(authentication);
        return ResponseEntity.ok(ApiResponse.success(governanceService.listActiveReports()));
    }

    @PostMapping("/reports/{reportCode}/execute")
    public ResponseEntity<ApiResponse<ReportExecutionResponse>> executeReport(
            Authentication authentication,
            @PathVariable String reportCode,
            @Valid @RequestBody ExecuteReportRequest request
    ) {
        User actor = securityService.requireAnalyticsExecution(authentication);
        return ResponseEntity.ok(ApiResponse.success(
                "Report execution logged",
                governanceService.executeReport(reportCode, request, actor)
        ));
    }

    @GetMapping("/reports/executions")
    public ResponseEntity<ApiResponse<AnalyticsPagedResponse<ReportExecutionResponse>>> searchReportExecutions(
            Authentication authentication,
            @RequestParam(required = false) Long reportId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        securityService.requireBusinessAnalyticsRead(authentication);
        Pageable pageable = buildPageable(page, size, Sort.by(Sort.Direction.DESC, "reportExecutionId"));
        return ResponseEntity.ok(ApiResponse.success(governanceService.searchReportExecutions(reportId, pageable)));
    }

    private Pageable buildPageable(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), AnalyticsConstants.MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }
}
