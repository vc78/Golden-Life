package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.ReportExecutionStatus;
import com.goldenlife.backend.modules.analytics.enums.ReportExecutionType;
import com.goldenlife.backend.modules.analytics.enums.ReportOutputFormat;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "report_execution_logs")
public class ReportExecutionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_execution_id")
    private Long reportExecutionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private ReportDefinition reportDefinition;

    @Column(name = "execution_reference", nullable = false, length = 100, unique = true)
    private String executionReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "executed_by")
    private User executedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_type", nullable = false)
    private ReportExecutionType executionType = ReportExecutionType.MANUAL;

    @Column(name = "filter_parameters", columnDefinition = "json")
    private String filterParameters;

    @Enumerated(EnumType.STRING)
    @Column(name = "output_format", nullable = false)
    private ReportOutputFormat outputFormat;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_status", nullable = false)
    private ReportExecutionStatus executionStatus = ReportExecutionStatus.QUEUED;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "execution_duration_seconds")
    private Integer executionDurationSeconds;

    @Column(name = "output_file_url", length = 1000)
    private String outputFileUrl;

    @Column(name = "output_file_size_bytes")
    private Long outputFileSizeBytes;

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getReportExecutionId() {
        return reportExecutionId;
    }

    public ReportDefinition getReportDefinition() {
        return reportDefinition;
    }

    public void setReportDefinition(ReportDefinition reportDefinition) {
        this.reportDefinition = reportDefinition;
    }

    public String getExecutionReference() {
        return executionReference;
    }

    public void setExecutionReference(String executionReference) {
        this.executionReference = executionReference;
    }

    public User getExecutedBy() {
        return executedBy;
    }

    public void setExecutedBy(User executedBy) {
        this.executedBy = executedBy;
    }

    public ReportExecutionType getExecutionType() {
        return executionType;
    }

    public void setExecutionType(ReportExecutionType executionType) {
        this.executionType = executionType;
    }

    public String getFilterParameters() {
        return filterParameters;
    }

    public void setFilterParameters(String filterParameters) {
        this.filterParameters = filterParameters;
    }

    public ReportOutputFormat getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(ReportOutputFormat outputFormat) {
        this.outputFormat = outputFormat;
    }

    public ReportExecutionStatus getExecutionStatus() {
        return executionStatus;
    }

    public void setExecutionStatus(ReportExecutionStatus executionStatus) {
        this.executionStatus = executionStatus;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Integer getExecutionDurationSeconds() {
        return executionDurationSeconds;
    }

    public void setExecutionDurationSeconds(Integer executionDurationSeconds) {
        this.executionDurationSeconds = executionDurationSeconds;
    }

    public String getOutputFileUrl() {
        return outputFileUrl;
    }

    public void setOutputFileUrl(String outputFileUrl) {
        this.outputFileUrl = outputFileUrl;
    }

    public Long getOutputFileSizeBytes() {
        return outputFileSizeBytes;
    }

    public void setOutputFileSizeBytes(Long outputFileSizeBytes) {
        this.outputFileSizeBytes = outputFileSizeBytes;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
