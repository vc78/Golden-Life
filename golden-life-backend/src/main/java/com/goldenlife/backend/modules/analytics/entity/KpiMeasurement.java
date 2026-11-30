package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.enums.KpiCalculationStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_measurements")
public class KpiMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_measurement_id")
    private Long kpiMeasurementId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kpi_id", nullable = false)
    private KpiDefinition kpiDefinition;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_period", nullable = false)
    private AggregationPeriod measurementPeriod;

    @Column(name = "period_start_date", nullable = false)
    private LocalDate periodStartDate;

    @Column(name = "period_end_date", nullable = false)
    private LocalDate periodEndDate;

    @Column(name = "actual_value", nullable = false, precision = 18, scale = 4)
    private BigDecimal actualValue;

    @Column(name = "target_value", precision = 18, scale = 4)
    private BigDecimal targetValue;

    @Column(name = "previous_period_value", precision = 18, scale = 4)
    private BigDecimal previousPeriodValue;

    @Column(name = "achievement_percentage", precision = 9, scale = 4)
    private BigDecimal achievementPercentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_status", nullable = false)
    private KpiCalculationStatus calculationStatus = KpiCalculationStatus.PENDING;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "calculation_notes", length = 1000)
    private String calculationNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getKpiMeasurementId() {
        return kpiMeasurementId;
    }

    public KpiDefinition getKpiDefinition() {
        return kpiDefinition;
    }

    public void setKpiDefinition(KpiDefinition kpiDefinition) {
        this.kpiDefinition = kpiDefinition;
    }

    public AggregationPeriod getMeasurementPeriod() {
        return measurementPeriod;
    }

    public void setMeasurementPeriod(AggregationPeriod measurementPeriod) {
        this.measurementPeriod = measurementPeriod;
    }

    public LocalDate getPeriodStartDate() {
        return periodStartDate;
    }

    public void setPeriodStartDate(LocalDate periodStartDate) {
        this.periodStartDate = periodStartDate;
    }

    public LocalDate getPeriodEndDate() {
        return periodEndDate;
    }

    public void setPeriodEndDate(LocalDate periodEndDate) {
        this.periodEndDate = periodEndDate;
    }

    public BigDecimal getActualValue() {
        return actualValue;
    }

    public void setActualValue(BigDecimal actualValue) {
        this.actualValue = actualValue;
    }

    public BigDecimal getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(BigDecimal targetValue) {
        this.targetValue = targetValue;
    }

    public BigDecimal getPreviousPeriodValue() {
        return previousPeriodValue;
    }

    public void setPreviousPeriodValue(BigDecimal previousPeriodValue) {
        this.previousPeriodValue = previousPeriodValue;
    }

    public BigDecimal getAchievementPercentage() {
        return achievementPercentage;
    }

    public void setAchievementPercentage(BigDecimal achievementPercentage) {
        this.achievementPercentage = achievementPercentage;
    }

    public KpiCalculationStatus getCalculationStatus() {
        return calculationStatus;
    }

    public void setCalculationStatus(KpiCalculationStatus calculationStatus) {
        this.calculationStatus = calculationStatus;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public User getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(User verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getCalculationNotes() {
        return calculationNotes;
    }

    public void setCalculationNotes(String calculationNotes) {
        this.calculationNotes = calculationNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
