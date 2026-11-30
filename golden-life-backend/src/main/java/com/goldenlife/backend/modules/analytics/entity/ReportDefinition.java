package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.ReportAccessLevel;
import com.goldenlife.backend.modules.analytics.enums.ReportDefinitionStatus;
import com.goldenlife.backend.modules.analytics.enums.ReportType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "report_definitions")
public class ReportDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @Column(name = "report_code", nullable = false, length = 100, unique = true)
    private String reportCode;

    @Column(name = "report_name", nullable = false, length = 200)
    private String reportName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_category_id", nullable = false)
    private ReportCategory reportCategory;

    @Column(name = "report_description", length = 1000)
    private String reportDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false)
    private ReportType reportType = ReportType.TABULAR;

    @Column(name = "data_source", nullable = false, length = 150)
    private String dataSource;

    @Column(name = "query_configuration", columnDefinition = "json")
    private String queryConfiguration;

    @Column(name = "filter_configuration", columnDefinition = "json")
    private String filterConfiguration;

    @Column(name = "output_formats", columnDefinition = "json")
    private String outputFormats;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private ReportAccessLevel accessLevel = ReportAccessLevel.INTERNAL;

    @Column(name = "is_system_report", nullable = false)
    private boolean systemReport = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_status", nullable = false)
    private ReportDefinitionStatus reportStatus = ReportDefinitionStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getReportId() {
        return reportId;
    }

    public String getReportCode() {
        return reportCode;
    }

    public void setReportCode(String reportCode) {
        this.reportCode = reportCode;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public ReportCategory getReportCategory() {
        return reportCategory;
    }

    public void setReportCategory(ReportCategory reportCategory) {
        this.reportCategory = reportCategory;
    }

    public String getReportDescription() {
        return reportDescription;
    }

    public void setReportDescription(String reportDescription) {
        this.reportDescription = reportDescription;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getQueryConfiguration() {
        return queryConfiguration;
    }

    public void setQueryConfiguration(String queryConfiguration) {
        this.queryConfiguration = queryConfiguration;
    }

    public String getFilterConfiguration() {
        return filterConfiguration;
    }

    public void setFilterConfiguration(String filterConfiguration) {
        this.filterConfiguration = filterConfiguration;
    }

    public String getOutputFormats() {
        return outputFormats;
    }

    public void setOutputFormats(String outputFormats) {
        this.outputFormats = outputFormats;
    }

    public ReportAccessLevel getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(ReportAccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }

    public boolean isSystemReport() {
        return systemReport;
    }

    public void setSystemReport(boolean systemReport) {
        this.systemReport = systemReport;
    }

    public ReportDefinitionStatus getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(ReportDefinitionStatus reportStatus) {
        this.reportStatus = reportStatus;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
