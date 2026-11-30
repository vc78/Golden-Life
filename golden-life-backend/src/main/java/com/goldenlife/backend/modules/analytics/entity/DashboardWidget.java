package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.WidgetStatus;
import com.goldenlife.backend.modules.analytics.enums.WidgetType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dashboard_widgets")
public class DashboardWidget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dashboard_widget_id")
    private Long dashboardWidgetId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dashboard_id", nullable = false)
    private DashboardDefinition dashboard;

    @Column(name = "widget_code", nullable = false, length = 100)
    private String widgetCode;

    @Column(name = "widget_title", nullable = false, length = 200)
    private String widgetTitle;

    @Column(name = "widget_description", length = 500)
    private String widgetDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "widget_type", nullable = false)
    private WidgetType widgetType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_id")
    private KpiDefinition kpiDefinition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id")
    private ReportDefinition reportDefinition;

    @Column(name = "widget_configuration", columnDefinition = "json")
    private String widgetConfiguration;

    @Column(name = "position_x", nullable = false)
    private int positionX = 0;

    @Column(name = "position_y", nullable = false)
    private int positionY = 0;

    @Column(name = "width", nullable = false)
    private int width = 4;

    @Column(name = "height", nullable = false)
    private int height = 3;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "widget_status", nullable = false)
    private WidgetStatus widgetStatus = WidgetStatus.ACTIVE;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getDashboardWidgetId() {
        return dashboardWidgetId;
    }

    public DashboardDefinition getDashboard() {
        return dashboard;
    }

    public void setDashboard(DashboardDefinition dashboard) {
        this.dashboard = dashboard;
    }

    public String getWidgetCode() {
        return widgetCode;
    }

    public void setWidgetCode(String widgetCode) {
        this.widgetCode = widgetCode;
    }

    public String getWidgetTitle() {
        return widgetTitle;
    }

    public void setWidgetTitle(String widgetTitle) {
        this.widgetTitle = widgetTitle;
    }

    public String getWidgetDescription() {
        return widgetDescription;
    }

    public void setWidgetDescription(String widgetDescription) {
        this.widgetDescription = widgetDescription;
    }

    public WidgetType getWidgetType() {
        return widgetType;
    }

    public void setWidgetType(WidgetType widgetType) {
        this.widgetType = widgetType;
    }

    public KpiDefinition getKpiDefinition() {
        return kpiDefinition;
    }

    public void setKpiDefinition(KpiDefinition kpiDefinition) {
        this.kpiDefinition = kpiDefinition;
    }

    public ReportDefinition getReportDefinition() {
        return reportDefinition;
    }

    public void setReportDefinition(ReportDefinition reportDefinition) {
        this.reportDefinition = reportDefinition;
    }

    public String getWidgetConfiguration() {
        return widgetConfiguration;
    }

    public void setWidgetConfiguration(String widgetConfiguration) {
        this.widgetConfiguration = widgetConfiguration;
    }

    public int getPositionX() {
        return positionX;
    }

    public void setPositionX(int positionX) {
        this.positionX = positionX;
    }

    public int getPositionY() {
        return positionY;
    }

    public void setPositionY(int positionY) {
        this.positionY = positionY;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public WidgetStatus getWidgetStatus() {
        return widgetStatus;
    }

    public void setWidgetStatus(WidgetStatus widgetStatus) {
        this.widgetStatus = widgetStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
