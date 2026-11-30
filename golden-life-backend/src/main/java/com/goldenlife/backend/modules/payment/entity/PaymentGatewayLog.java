package com.goldenlife.backend.modules.payment.entity;

import com.goldenlife.backend.modules.payment.enums.GatewayLogDirection;
import com.goldenlife.backend.modules.payment.enums.GatewayLogEventType;
import com.goldenlife.backend.modules.payment.enums.GatewayProcessingStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment_gateway_logs")
public class PaymentGatewayLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "gateway_log_id")
    private Long gatewayLogId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private PaymentTransaction transaction;

    @Column(name = "payment_provider", nullable = false, length = 100)
    private String paymentProvider;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private GatewayLogEventType eventType;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false)
    private GatewayLogDirection direction;

    @Column(name = "gateway_event_id", length = 150)
    private String gatewayEventId;

    @Column(name = "request_reference", length = 150)
    private String requestReference;

    @Column(name = "response_status_code")
    private Short responseStatusCode;

    @Column(name = "request_payload", columnDefinition = "json")
    private String requestPayload;

    @Column(name = "response_payload", columnDefinition = "json")
    private String responsePayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false)
    private GatewayProcessingStatus processingStatus = GatewayProcessingStatus.RECEIVED;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt = LocalDateTime.now();

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public PaymentGatewayLog() {
    }

    public Long getGatewayLogId() {
        return gatewayLogId;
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

    public String getPaymentProvider() {
        return paymentProvider;
    }

    public void setPaymentProvider(String paymentProvider) {
        this.paymentProvider = paymentProvider;
    }

    public GatewayLogEventType getEventType() {
        return eventType;
    }

    public void setEventType(GatewayLogEventType eventType) {
        this.eventType = eventType;
    }

    public GatewayLogDirection getDirection() {
        return direction;
    }

    public void setDirection(GatewayLogDirection direction) {
        this.direction = direction;
    }

    public String getGatewayEventId() {
        return gatewayEventId;
    }

    public void setGatewayEventId(String gatewayEventId) {
        this.gatewayEventId = gatewayEventId;
    }

    public String getRequestReference() {
        return requestReference;
    }

    public void setRequestReference(String requestReference) {
        this.requestReference = requestReference;
    }

    public Short getResponseStatusCode() {
        return responseStatusCode;
    }

    public void setResponseStatusCode(Short responseStatusCode) {
        this.responseStatusCode = responseStatusCode;
    }

    public String getRequestPayload() {
        return requestPayload;
    }

    public void setRequestPayload(String requestPayload) {
        this.requestPayload = requestPayload;
    }

    public String getResponsePayload() {
        return responsePayload;
    }

    public void setResponsePayload(String responsePayload) {
        this.responsePayload = responsePayload;
    }

    public GatewayProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(GatewayProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
