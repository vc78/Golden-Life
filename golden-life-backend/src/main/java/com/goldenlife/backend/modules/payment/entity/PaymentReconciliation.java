package com.goldenlife.backend.modules.payment.entity;

import com.goldenlife.backend.modules.payment.enums.ReconciliationStatus;
import com.goldenlife.backend.modules.payment.enums.ReconciliationType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_reconciliations")
public class PaymentReconciliation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reconciliation_id")
    private Long reconciliationId;

    @Column(name = "reconciliation_number", nullable = false, length = 50, unique = true)
    private String reconciliationNumber;

    @Column(name = "payment_provider", nullable = false, length = 100)
    private String paymentProvider;

    @Enumerated(EnumType.STRING)
    @Column(name = "reconciliation_type", nullable = false)
    private ReconciliationType reconciliationType = ReconciliationType.DAILY;

    @Enumerated(EnumType.STRING)
    @Column(name = "reconciliation_status", nullable = false)
    private ReconciliationStatus reconciliationStatus = ReconciliationStatus.PENDING;

    @Column(name = "period_start", nullable = false)
    private LocalDateTime periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDateTime periodEnd;

    @Column(name = "total_gateway_transactions", nullable = false)
    private int totalGatewayTransactions = 0;

    @Column(name = "total_internal_transactions", nullable = false)
    private int totalInternalTransactions = 0;

    @Column(name = "gateway_total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal gatewayTotalAmount = BigDecimal.ZERO;

    @Column(name = "internal_total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal internalTotalAmount = BigDecimal.ZERO;

    @Column(name = "discrepancy_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discrepancyAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiated_by")
    private User initiatedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "reconciliation_notes", length = 2000)
    private String reconciliationNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public PaymentReconciliation() {
    }

    public Long getReconciliationId() {
        return reconciliationId;
    }

    public String getReconciliationNumber() {
        return reconciliationNumber;
    }

    public void setReconciliationNumber(String reconciliationNumber) {
        this.reconciliationNumber = reconciliationNumber;
    }

    public String getPaymentProvider() {
        return paymentProvider;
    }

    public void setPaymentProvider(String paymentProvider) {
        this.paymentProvider = paymentProvider;
    }

    public ReconciliationType getReconciliationType() {
        return reconciliationType;
    }

    public void setReconciliationType(ReconciliationType reconciliationType) {
        this.reconciliationType = reconciliationType;
    }

    public ReconciliationStatus getReconciliationStatus() {
        return reconciliationStatus;
    }

    public void setReconciliationStatus(ReconciliationStatus reconciliationStatus) {
        this.reconciliationStatus = reconciliationStatus;
    }

    public LocalDateTime getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDateTime periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDateTime getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDateTime periodEnd) {
        this.periodEnd = periodEnd;
    }

    public int getTotalGatewayTransactions() {
        return totalGatewayTransactions;
    }

    public void setTotalGatewayTransactions(int totalGatewayTransactions) {
        this.totalGatewayTransactions = totalGatewayTransactions;
    }

    public int getTotalInternalTransactions() {
        return totalInternalTransactions;
    }

    public void setTotalInternalTransactions(int totalInternalTransactions) {
        this.totalInternalTransactions = totalInternalTransactions;
    }

    public BigDecimal getGatewayTotalAmount() {
        return gatewayTotalAmount;
    }

    public void setGatewayTotalAmount(BigDecimal gatewayTotalAmount) {
        this.gatewayTotalAmount = gatewayTotalAmount;
    }

    public BigDecimal getInternalTotalAmount() {
        return internalTotalAmount;
    }

    public void setInternalTotalAmount(BigDecimal internalTotalAmount) {
        this.internalTotalAmount = internalTotalAmount;
    }

    public BigDecimal getDiscrepancyAmount() {
        return discrepancyAmount;
    }

    public void setDiscrepancyAmount(BigDecimal discrepancyAmount) {
        this.discrepancyAmount = discrepancyAmount;
    }

    public User getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(User initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public User getCompletedBy() {
        return completedBy;
    }

    public void setCompletedBy(User completedBy) {
        this.completedBy = completedBy;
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

    public String getReconciliationNotes() {
        return reconciliationNotes;
    }

    public void setReconciliationNotes(String reconciliationNotes) {
        this.reconciliationNotes = reconciliationNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
