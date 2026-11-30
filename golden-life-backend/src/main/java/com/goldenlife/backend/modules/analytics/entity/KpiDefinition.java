package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import com.goldenlife.backend.modules.analytics.enums.KpiCategory;
import com.goldenlife.backend.modules.analytics.enums.KpiStatus;
import com.goldenlife.backend.modules.analytics.enums.MeasurementUnit;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_definitions")
public class KpiDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_id")
    private Long kpiId;

    @Column(name = "kpi_code", nullable = false, length = 100, unique = true)
    private String kpiCode;

    @Column(name = "kpi_name", nullable = false, length = 200)
    private String kpiName;

    @Column(name = "kpi_description", length = 1000)
    private String kpiDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_category", nullable = false)
    private KpiCategory kpiCategory;

    @Column(name = "calculation_method", nullable = false, columnDefinition = "text")
    private String calculationMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_unit", nullable = false)
    private MeasurementUnit measurementUnit;

    @Column(name = "target_value", precision = 18, scale = 4)
    private BigDecimal targetValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "aggregation_period", nullable = false)
    private AggregationPeriod aggregationPeriod = AggregationPeriod.MONTHLY;

    @Column(name = "is_system_kpi", nullable = false)
    private boolean systemKpi = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_status", nullable = false)
    private KpiStatus kpiStatus = KpiStatus.ACTIVE;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getKpiId() {
        return kpiId;
    }

    public String getKpiCode() {
        return kpiCode;
    }

    public void setKpiCode(String kpiCode) {
        this.kpiCode = kpiCode;
    }

    public String getKpiName() {
        return kpiName;
    }

    public void setKpiName(String kpiName) {
        this.kpiName = kpiName;
    }

    public String getKpiDescription() {
        return kpiDescription;
    }

    public void setKpiDescription(String kpiDescription) {
        this.kpiDescription = kpiDescription;
    }

    public KpiCategory getKpiCategory() {
        return kpiCategory;
    }

    public void setKpiCategory(KpiCategory kpiCategory) {
        this.kpiCategory = kpiCategory;
    }

    public String getCalculationMethod() {
        return calculationMethod;
    }

    public void setCalculationMethod(String calculationMethod) {
        this.calculationMethod = calculationMethod;
    }

    public MeasurementUnit getMeasurementUnit() {
        return measurementUnit;
    }

    public void setMeasurementUnit(MeasurementUnit measurementUnit) {
        this.measurementUnit = measurementUnit;
    }

    public BigDecimal getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(BigDecimal targetValue) {
        this.targetValue = targetValue;
    }

    public AggregationPeriod getAggregationPeriod() {
        return aggregationPeriod;
    }

    public void setAggregationPeriod(AggregationPeriod aggregationPeriod) {
        this.aggregationPeriod = aggregationPeriod;
    }

    public boolean isSystemKpi() {
        return systemKpi;
    }

    public void setSystemKpi(boolean systemKpi) {
        this.systemKpi = systemKpi;
    }

    public KpiStatus getKpiStatus() {
        return kpiStatus;
    }

    public void setKpiStatus(KpiStatus kpiStatus) {
        this.kpiStatus = kpiStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
