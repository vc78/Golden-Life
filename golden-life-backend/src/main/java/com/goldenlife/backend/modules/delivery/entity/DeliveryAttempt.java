package com.goldenlife.backend.modules.delivery.entity;

import com.goldenlife.backend.modules.delivery.enums.AttemptStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_attempts")
public class DeliveryAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_attempt_id")
    private Long deliveryAttemptId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_assignment_id", nullable = false)
    private DeliveryAssignment deliveryAssignment;

    @Column(name = "attempt_number", nullable = false)
    private Short attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "attempt_status", nullable = false)
    private AttemptStatus attemptStatus;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt;

    @Column(name = "next_attempt_at")
    private LocalDateTime nextAttemptAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attempted_by")
    private User attemptedBy;

    @Column(name = "customer_contacted", nullable = false)
    private boolean customerContacted;

    @Column(name = "customer_response", length = 500)
    private String customerResponse;

    @Column(name = "location_description", length = 500)
    private String locationDescription;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getDeliveryAttemptId() { return deliveryAttemptId; }
    public DeliveryAssignment getDeliveryAssignment() { return deliveryAssignment; }
    public void setDeliveryAssignment(DeliveryAssignment deliveryAssignment) { this.deliveryAssignment = deliveryAssignment; }
    public Short getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Short attemptNumber) { this.attemptNumber = attemptNumber; }
    public AttemptStatus getAttemptStatus() { return attemptStatus; }
    public void setAttemptStatus(AttemptStatus attemptStatus) { this.attemptStatus = attemptStatus; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(LocalDateTime attemptedAt) { this.attemptedAt = attemptedAt; }
    public LocalDateTime getNextAttemptAt() { return nextAttemptAt; }
    public void setNextAttemptAt(LocalDateTime nextAttemptAt) { this.nextAttemptAt = nextAttemptAt; }
    public User getAttemptedBy() { return attemptedBy; }
    public void setAttemptedBy(User attemptedBy) { this.attemptedBy = attemptedBy; }
    public boolean isCustomerContacted() { return customerContacted; }
    public void setCustomerContacted(boolean customerContacted) { this.customerContacted = customerContacted; }
    public String getCustomerResponse() { return customerResponse; }
    public void setCustomerResponse(String customerResponse) { this.customerResponse = customerResponse; }
    public String getLocationDescription() { return locationDescription; }
    public void setLocationDescription(String locationDescription) { this.locationDescription = locationDescription; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
