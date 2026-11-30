package com.goldenlife.backend.modules.analytics.service;

import com.goldenlife.backend.modules.analytics.dto.request.ExecuteReportRequest;
import com.goldenlife.backend.modules.analytics.dto.request.KpiCalculationRequest;
import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsPagedResponse;
import com.goldenlife.backend.modules.analytics.dto.response.GovernanceAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.kpi.KpiFormulaCatalog.KpiSpecification;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface KpiAndReportGovernanceService {

    List<KpiSpecification> listKpiSpecifications();

    List<KpiDefinitionResponse> listActiveKpiDefinitions();

    KpiMeasurementResponse calculateAndRecordKpi(KpiCalculationRequest request);

    AnalyticsPagedResponse<KpiMeasurementResponse> searchKpiMeasurements(
            String kpiCode,
            AggregationPeriod period,
            Pageable pageable
    );

    List<DashboardResponse> listActiveDashboards();

    DashboardResponse getDashboardByCode(String dashboardCode);

    List<ReportDefinitionResponse> listActiveReports();

    ReportExecutionResponse executeReport(String reportCode, ExecuteReportRequest request, User executedBy);

    AnalyticsPagedResponse<ReportExecutionResponse> searchReportExecutions(Long reportId, Pageable pageable);
}
