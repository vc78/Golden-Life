package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.enums.RenewalStatus;
import com.goldenlife.backend.modules.payment.entity.Payment;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "membership_renewals")
public class MembershipRenewal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "renewal_id")
    private Long renewalId;

    @Column(name = "renewal_number", nullable = false, length = 60, unique = true)
    private String renewalNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private CustomerMembership customerMembership;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(name = "renewal_status", nullable = false)
    private RenewalStatus renewalStatus = RenewalStatus.INITIATED;

    @Column(name = "previous_expiry_date")
    private LocalDate previousExpiryDate;

    @Column(name = "new_expiry_date")
    private LocalDate newExpiryDate;

    @Column(name = "renewal_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal renewalAmount;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = MembershipConstants.DEFAULT_CURRENCY;

    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt = LocalDateTime.now();

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;

    @Column(name = "renewal_notes", length = 1000)
    private String renewalNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MembershipRenewal() {
    }

    public Long getRenewalId() {
        return renewalId;
    }

    public String getRenewalNumber() {
        return renewalNumber;
    }

    public void setRenewalNumber(String renewalNumber) {
        this.renewalNumber = renewalNumber;
    }

    public CustomerMembership getCustomerMembership() {
        return customerMembership;
    }

    public void setCustomerMembership(CustomerMembership customerMembership) {
        this.customerMembership = customerMembership;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public RenewalStatus getRenewalStatus() {
        return renewalStatus;
    }

    public void setRenewalStatus(RenewalStatus renewalStatus) {
        this.renewalStatus = renewalStatus;
    }

    public LocalDate getPreviousExpiryDate() {
        return previousExpiryDate;
    }

    public void setPreviousExpiryDate(LocalDate previousExpiryDate) {
        this.previousExpiryDate = previousExpiryDate;
    }

    public LocalDate getNewExpiryDate() {
        return newExpiryDate;
    }

    public void setNewExpiryDate(LocalDate newExpiryDate) {
        this.newExpiryDate = newExpiryDate;
    }

    public BigDecimal getRenewalAmount() {
        return renewalAmount;
    }

    public void setRenewalAmount(BigDecimal renewalAmount) {
        this.renewalAmount = renewalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public LocalDateTime getInitiatedAt() {
        return initiatedAt;
    }

    public void setInitiatedAt(LocalDateTime initiatedAt) {
        this.initiatedAt = initiatedAt;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public User getProcessedBy() {
        return processedBy;
    }

    public void setProcessedBy(User processedBy) {
        this.processedBy = processedBy;
    }

    public String getRenewalNotes() {
        return renewalNotes;
    }

    public void setRenewalNotes(String renewalNotes) {
        this.renewalNotes = renewalNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
