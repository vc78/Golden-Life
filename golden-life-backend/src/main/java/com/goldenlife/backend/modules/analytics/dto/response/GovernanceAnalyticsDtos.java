package com.goldenlife.backend.modules.analytics.dto.response;

import com.goldenlife.backend.modules.analytics.enums.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record GovernanceAnalyticsDtos() {

    public record KpiDefinitionResponse(
            Long kpiId,
            String kpiCode,
            String kpiName,
            String kpiDescription,
            KpiCategory kpiCategory,
            String calculationMethod,
            MeasurementUnit measurementUnit,
            BigDecimal targetValue,
            AggregationPeriod aggregationPeriod,
            boolean systemKpi,
            KpiStatus kpiStatus
    ) {
    }

    public record KpiMeasurementResponse(
            Long kpiMeasurementId,
            String kpiCode,
            String kpiName,
            AggregationPeriod measurementPeriod,
            LocalDate periodStartDate,
            LocalDate periodEndDate,
            BigDecimal actualValue,
            BigDecimal targetValue,
            BigDecimal previousPeriodValue,
            BigDecimal achievementPercentage,
            KpiCalculationStatus calculationStatus,
            LocalDateTime calculatedAt
    ) {
    }

    public record DashboardResponse(
            Long dashboardId,
            String dashboardCode,
            String dashboardName,
            String dashboardDescription,
            DashboardType dashboardType,
            DashboardVisibility visibility,
            DashboardStatus dashboardStatus,
            List<DashboardWidgetResponse> widgets
    ) {
    }

    public record DashboardWidgetResponse(
            Long dashboardWidgetId,
            String widgetCode,
            String widgetTitle,
            WidgetType widgetType,
            String kpiCode,
            String reportCode,
            int positionX,
            int positionY,
            int width,
            int height,
            int displayOrder
    ) {
    }

    public record ReportDefinitionResponse(
            Long reportId,
            String reportCode,
            String reportName,
            String categoryName,
            ReportType reportType,
            String dataSource,
            ReportAccessLevel accessLevel,
            ReportDefinitionStatus reportStatus
    ) {
    }

    public record ReportExecutionResponse(
            Long reportExecutionId,
            String executionReference,
            String reportCode,
            ReportOutputFormat outputFormat,
            ReportExecutionStatus executionStatus,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            Integer executionDurationSeconds,
            String errorMessage
    ) {
    }
}
