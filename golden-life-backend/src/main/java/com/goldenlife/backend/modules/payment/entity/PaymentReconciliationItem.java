package com.goldenlife.backend.modules.payment.entity;

import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.enums.ReconciliationItemType;
import com.goldenlife.backend.modules.payment.enums.ReconciliationMatchStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_reconciliation_items")
public class PaymentReconciliationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reconciliation_item_id")
    private Long reconciliationItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reconciliation_id", nullable = false)
    private PaymentReconciliation reconciliation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private PaymentTransaction transaction;

    @Column(name = "gateway_transaction_reference", length = 150)
    private String gatewayTransactionReference;

    @Column(name = "gateway_order_reference", length = 150)
    private String gatewayOrderReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false)
    private ReconciliationItemType itemType;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_status", nullable = false)
    private ReconciliationMatchStatus matchStatus = ReconciliationMatchStatus.UNDER_REVIEW;

    @Column(name = "internal_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal internalAmount = BigDecimal.ZERO;

    @Column(name = "gateway_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal gatewayAmount = BigDecimal.ZERO;

    @Column(name = "discrepancy_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal discrepancyAmount = BigDecimal.ZERO;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = PaymentConstants.DEFAULT_CURRENCY;

    @Column(name = "gateway_transaction_date")
    private LocalDateTime gatewayTransactionDate;

    @Column(name = "internal_transaction_date")
    private LocalDateTime internalTransactionDate;

    @Column(name = "investigation_notes", length = 2000)
    private String investigationNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public PaymentReconciliationItem() {
    }

    public Long getReconciliationItemId() {
        return reconciliationItemId;
    }

    public PaymentReconciliation getReconciliation() {
        return reconciliation;
    }

    public void setReconciliation(PaymentReconciliation reconciliation) {
        this.reconciliation = reconciliation;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public PaymentTransaction getTransaction() {
        return transaction;
    }

    public void setTransaction(PaymentTransaction transaction) {
        this.transaction = transaction;
    }

    public String getGatewayTransactionReference() {
        return gatewayTransactionReference;
    }

    public void setGatewayTransactionReference(String gatewayTransactionReference) {
        this.gatewayTransactionReference = gatewayTransactionReference;
    }

    public String getGatewayOrderReference() {
        return gatewayOrderReference;
    }

    public void setGatewayOrderReference(String gatewayOrderReference) {
        this.gatewayOrderReference = gatewayOrderReference;
    }

    public ReconciliationItemType getItemType() {
        return itemType;
    }

    public void setItemType(ReconciliationItemType itemType) {
        this.itemType = itemType;
    }

    public ReconciliationMatchStatus getMatchStatus() {
        return matchStatus;
    }

    public void setMatchStatus(ReconciliationMatchStatus matchStatus) {
        this.matchStatus = matchStatus;
    }

    public BigDecimal getInternalAmount() {
        return internalAmount;
    }

    public void setInternalAmount(BigDecimal internalAmount) {
        this.internalAmount = internalAmount;
    }

    public BigDecimal getGatewayAmount() {
        return gatewayAmount;
    }

    public void setGatewayAmount(BigDecimal gatewayAmount) {
        this.gatewayAmount = gatewayAmount;
    }

    public BigDecimal getDiscrepancyAmount() {
        return discrepancyAmount;
    }

    public void setDiscrepancyAmount(BigDecimal discrepancyAmount) {
        this.discrepancyAmount = discrepancyAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public LocalDateTime getGatewayTransactionDate() {
        return gatewayTransactionDate;
    }

    public void setGatewayTransactionDate(LocalDateTime gatewayTransactionDate) {
        this.gatewayTransactionDate = gatewayTransactionDate;
    }

    public LocalDateTime getInternalTransactionDate() {
        return internalTransactionDate;
    }

    public void setInternalTransactionDate(LocalDateTime internalTransactionDate) {
        this.internalTransactionDate = internalTransactionDate;
    }

    public String getInvestigationNotes() {
        return investigationNotes;
    }

    public void setInvestigationNotes(String investigationNotes) {
        this.investigationNotes = investigationNotes;
    }

    public User getResolvedBy() {
        return resolvedBy;
    }

    public void setResolvedBy(User resolvedBy) {
        this.resolvedBy = resolvedBy;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
