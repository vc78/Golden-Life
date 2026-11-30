package com.goldenlife.backend.modules.procurement.entity;

import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier_performance")
public class SupplierPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "performance_id")
    private Long performanceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "evaluation_period_start", nullable = false)
    private LocalDate evaluationPeriodStart;

    @Column(name = "evaluation_period_end", nullable = false)
    private LocalDate evaluationPeriodEnd;

    @Column(name = "total_purchase_orders", nullable = false)
    private int totalPurchaseOrders = 0;

    @Column(name = "completed_purchase_orders", nullable = false)
    private int completedPurchaseOrders = 0;

    @Column(name = "on_time_deliveries", nullable = false)
    private int onTimeDeliveries = 0;

    @Column(name = "late_deliveries", nullable = false)
    private int lateDeliveries = 0;

    @Column(name = "total_units_received", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalUnitsReceived = BigDecimal.ZERO.setScale(3);

    @Column(name = "total_units_accepted", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalUnitsAccepted = BigDecimal.ZERO.setScale(3);

    @Column(name = "total_units_rejected", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalUnitsRejected = BigDecimal.ZERO.setScale(3);

    @Column(name = "average_delivery_delay_days", precision = 8, scale = 2)
    private BigDecimal averageDeliveryDelayDays;

    @Column(name = "quality_score", precision = 5, scale = 2)
    private BigDecimal qualityScore;

    @Column(name = "delivery_score", precision = 5, scale = 2)
    private BigDecimal deliveryScore;

    @Column(name = "overall_score", precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "evaluation_notes", columnDefinition = "text")
    private String evaluationNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluated_by")
    private User evaluatedBy;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getPerformanceId() {
        return performanceId;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public LocalDate getEvaluationPeriodStart() {
        return evaluationPeriodStart;
    }

    public void setEvaluationPeriodStart(LocalDate evaluationPeriodStart) {
        this.evaluationPeriodStart = evaluationPeriodStart;
    }

    public LocalDate getEvaluationPeriodEnd() {
        return evaluationPeriodEnd;
    }

    public void setEvaluationPeriodEnd(LocalDate evaluationPeriodEnd) {
        this.evaluationPeriodEnd = evaluationPeriodEnd;
    }

    public int getTotalPurchaseOrders() {
        return totalPurchaseOrders;
    }

    public void setTotalPurchaseOrders(int totalPurchaseOrders) {
        this.totalPurchaseOrders = totalPurchaseOrders;
    }

    public int getCompletedPurchaseOrders() {
        return completedPurchaseOrders;
    }

    public void setCompletedPurchaseOrders(int completedPurchaseOrders) {
        this.completedPurchaseOrders = completedPurchaseOrders;
    }

    public int getOnTimeDeliveries() {
        return onTimeDeliveries;
    }

    public void setOnTimeDeliveries(int onTimeDeliveries) {
        this.onTimeDeliveries = onTimeDeliveries;
    }

    public int getLateDeliveries() {
        return lateDeliveries;
    }

    public void setLateDeliveries(int lateDeliveries) {
        this.lateDeliveries = lateDeliveries;
    }

    public BigDecimal getTotalUnitsReceived() {
        return totalUnitsReceived;
    }

    public void setTotalUnitsReceived(BigDecimal totalUnitsReceived) {
        this.totalUnitsReceived = totalUnitsReceived;
    }

    public BigDecimal getTotalUnitsAccepted() {
        return totalUnitsAccepted;
    }

    public void setTotalUnitsAccepted(BigDecimal totalUnitsAccepted) {
        this.totalUnitsAccepted = totalUnitsAccepted;
    }

    public BigDecimal getTotalUnitsRejected() {
        return totalUnitsRejected;
    }

    public void setTotalUnitsRejected(BigDecimal totalUnitsRejected) {
        this.totalUnitsRejected = totalUnitsRejected;
    }

    public BigDecimal getAverageDeliveryDelayDays() {
        return averageDeliveryDelayDays;
    }

    public void setAverageDeliveryDelayDays(BigDecimal averageDeliveryDelayDays) {
        this.averageDeliveryDelayDays = averageDeliveryDelayDays;
    }

    public BigDecimal getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(BigDecimal qualityScore) {
        this.qualityScore = qualityScore;
    }

    public BigDecimal getDeliveryScore() {
        return deliveryScore;
    }

    public void setDeliveryScore(BigDecimal deliveryScore) {
        this.deliveryScore = deliveryScore;
    }

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(BigDecimal overallScore) {
        this.overallScore = overallScore;
    }

    public String getEvaluationNotes() {
        return evaluationNotes;
    }

    public void setEvaluationNotes(String evaluationNotes) {
        this.evaluationNotes = evaluationNotes;
    }

    public User getEvaluatedBy() {
        return evaluatedBy;
    }

    public void setEvaluatedBy(User evaluatedBy) {
        this.evaluatedBy = evaluatedBy;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
