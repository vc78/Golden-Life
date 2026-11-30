package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.constants.MembershipConstants;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentPurpose;
import com.goldenlife.backend.modules.membership.enums.MembershipPaymentStatus;
import com.goldenlife.backend.modules.payment.entity.Payment;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "membership_payments")
public class MembershipPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_payment_id")
    private Long membershipPaymentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private CustomerMembership customerMembership;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_purpose", nullable = false)
    private MembershipPaymentPurpose paymentPurpose;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency_code", nullable = false, columnDefinition = "char(3)")
    private String currencyCode = MembershipConstants.DEFAULT_CURRENCY;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private MembershipPaymentStatus paymentStatus = MembershipPaymentStatus.PENDING;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MembershipPayment() {
    }

    public Long getMembershipPaymentId() {
        return membershipPaymentId;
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

    public MembershipPaymentPurpose getPaymentPurpose() {
        return paymentPurpose;
    }

    public void setPaymentPurpose(MembershipPaymentPurpose paymentPurpose) {
        this.paymentPurpose = paymentPurpose;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public MembershipPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(MembershipPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
