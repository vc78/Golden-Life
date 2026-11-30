package com.goldenlife.backend.modules.analytics.mapper;

import com.goldenlife.backend.modules.analytics.dto.response.GovernanceAnalyticsDtos.*;
import com.goldenlife.backend.modules.analytics.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AnalyticsMapper {

    public KpiDefinitionResponse toKpiDefinitionResponse(KpiDefinition entity) {
        return new KpiDefinitionResponse(
                entity.getKpiId(),
                entity.getKpiCode(),
                entity.getKpiName(),
                entity.getKpiDescription(),
                entity.getKpiCategory(),
                entity.getCalculationMethod(),
                entity.getMeasurementUnit(),
                entity.getTargetValue(),
                entity.getAggregationPeriod(),
                entity.isSystemKpi(),
                entity.getKpiStatus()
        );
    }

    public KpiMeasurementResponse toKpiMeasurementResponse(KpiMeasurement entity) {
        return new KpiMeasurementResponse(
                entity.getKpiMeasurementId(),
                entity.getKpiDefinition().getKpiCode(),
                entity.getKpiDefinition().getKpiName(),
                entity.getMeasurementPeriod(),
                entity.getPeriodStartDate(),
                entity.getPeriodEndDate(),
                entity.getActualValue(),
                entity.getTargetValue(),
                entity.getPreviousPeriodValue(),
                entity.getAchievementPercentage(),
                entity.getCalculationStatus(),
                entity.getCalculatedAt()
        );
    }

    public DashboardResponse toDashboardResponse(DashboardDefinition dashboard, List<DashboardWidget> widgets) {
        return new DashboardResponse(
                dashboard.getDashboardId(),
                dashboard.getDashboardCode(),
                dashboard.getDashboardName(),
                dashboard.getDashboardDescription(),
                dashboard.getDashboardType(),
                dashboard.getVisibility(),
                dashboard.getDashboardStatus(),
                widgets.stream().map(this::toWidgetResponse).toList()
        );
    }

    public DashboardWidgetResponse toWidgetResponse(DashboardWidget w) {
        return new DashboardWidgetResponse(
                w.getDashboardWidgetId(),
                w.getWidgetCode(),
                w.getWidgetTitle(),
                w.getWidgetType(),
                w.getKpiDefinition() != null ? w.getKpiDefinition().getKpiCode() : null,
                w.getReportDefinition() != null ? w.getReportDefinition().getReportCode() : null,
                w.getPositionX(),
                w.getPositionY(),
                w.getWidth(),
                w.getHeight(),
                w.getDisplayOrder()
        );
    }

    public ReportDefinitionResponse toReportDefinitionResponse(ReportDefinition report) {
        return new ReportDefinitionResponse(
                report.getReportId(),
                report.getReportCode(),
                report.getReportName(),
                report.getReportCategory() != null ? report.getReportCategory().getCategoryName() : null,
                report.getReportType(),
                report.getDataSource(),
                report.getAccessLevel(),
                report.getReportStatus()
        );
    }

    public ReportExecutionResponse toReportExecutionResponse(ReportExecutionLog log) {
        return new ReportExecutionResponse(
                log.getReportExecutionId(),
                log.getExecutionReference(),
                log.getReportDefinition().getReportCode(),
                log.getOutputFormat(),
                log.getExecutionStatus(),
                log.getStartedAt(),
                log.getCompletedAt(),
                log.getExecutionDurationSeconds(),
                log.getErrorMessage()
        );
    }
}
