package com.goldenlife.backend.modules.payment.entity;

import com.goldenlife.backend.modules.payment.constants.PaymentConstants;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionStatus;
import com.goldenlife.backend.modules.payment.enums.PaymentTransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Column(name = "transaction_reference", nullable = false, length = 150, unique = true)
    private String transactionReference;

    @Column(name = "provider_transaction_id", length = 150, unique = true)
    private String providerTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private PaymentTransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_status", nullable = false)
    private PaymentTransactionStatus transactionStatus = PaymentTransactionStatus.INITIATED;

    @Column(name = "transaction_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = PaymentConstants.DEFAULT_CURRENCY;

    @Column(name = "provider_response_code", length = 100)
    private String providerResponseCode;

    @Column(name = "provider_response_message", length = 500)
    private String providerResponseMessage;

    @Column(name = "request_reference", length = 150)
    private String requestReference;

    @Column(name = "transaction_started_at", nullable = false)
    private LocalDateTime transactionStartedAt = LocalDateTime.now();

    @Column(name = "transaction_completed_at")
    private LocalDateTime transactionCompletedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public PaymentTransaction() {
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getProviderTransactionId() {
        return providerTransactionId;
    }

    public void setProviderTransactionId(String providerTransactionId) {
        this.providerTransactionId = providerTransactionId;
    }

    public PaymentTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(PaymentTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public PaymentTransactionStatus getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(PaymentTransactionStatus transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(BigDecimal transactionAmount) {
        this.transactionAmount = transactionAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getProviderResponseCode() {
        return providerResponseCode;
    }

    public void setProviderResponseCode(String providerResponseCode) {
        this.providerResponseCode = providerResponseCode;
    }

    public String getProviderResponseMessage() {
        return providerResponseMessage;
    }

    public void setProviderResponseMessage(String providerResponseMessage) {
        this.providerResponseMessage = providerResponseMessage;
    }

    public String getRequestReference() {
        return requestReference;
    }

    public void setRequestReference(String requestReference) {
        this.requestReference = requestReference;
    }

    public LocalDateTime getTransactionStartedAt() {
        return transactionStartedAt;
    }

    public void setTransactionStartedAt(LocalDateTime transactionStartedAt) {
        this.transactionStartedAt = transactionStartedAt;
    }

    public LocalDateTime getTransactionCompletedAt() {
        return transactionCompletedAt;
    }

    public void setTransactionCompletedAt(LocalDateTime transactionCompletedAt) {
        this.transactionCompletedAt = transactionCompletedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
