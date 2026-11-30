package com.goldenlife.backend.modules.finance.entity;

import com.goldenlife.backend.modules.finance.enums.FinancialTransactionStatus;
import com.goldenlife.backend.modules.finance.enums.FinancialTransactionType;
import com.goldenlife.backend.modules.finance.enums.TransactionDirection;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "financial_transaction_id")
    private Long financialTransactionId;

    @Column(name = "transaction_reference", nullable = false, length = 100, unique = true)
    private String transactionReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private FinancialTransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_direction", nullable = false)
    private TransactionDirection transactionDirection;

    @Column(name = "reference_type", length = 50)
    private String referenceType;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "transaction_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = "INR";

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_status", nullable = false)
    private FinancialTransactionStatus transactionStatus = FinancialTransactionStatus.PENDING;

    @Column(name = "external_transaction_reference", length = 150)
    private String externalTransactionReference;

    @Column(name = "recorded_by")
    private Long recordedBy;

    @Column(name = "transaction_description", length = 500)
    private String transactionDescription;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getFinancialTransactionId() { return financialTransactionId; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public FinancialTransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(FinancialTransactionType transactionType) { this.transactionType = transactionType; }
    public TransactionDirection getTransactionDirection() { return transactionDirection; }
    public void setTransactionDirection(TransactionDirection transactionDirection) { this.transactionDirection = transactionDirection; }
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }
    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }
    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal transactionAmount) { this.transactionAmount = transactionAmount; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    public FinancialTransactionStatus getTransactionStatus() { return transactionStatus; }
    public void setTransactionStatus(FinancialTransactionStatus transactionStatus) { this.transactionStatus = transactionStatus; }
    public String getExternalTransactionReference() { return externalTransactionReference; }
    public void setExternalTransactionReference(String externalTransactionReference) { this.externalTransactionReference = externalTransactionReference; }
    public Long getRecordedBy() { return recordedBy; }
    public void setRecordedBy(Long recordedBy) { this.recordedBy = recordedBy; }
    public String getTransactionDescription() { return transactionDescription; }
    public void setTransactionDescription(String transactionDescription) { this.transactionDescription = transactionDescription; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
