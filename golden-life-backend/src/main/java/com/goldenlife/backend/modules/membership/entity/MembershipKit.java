package com.goldenlife.backend.modules.membership.entity;

import com.goldenlife.backend.modules.membership.enums.KitStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "membership_kits")
public class MembershipKit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "membership_kit_id")
    private Long membershipKitId;

    @Column(name = "kit_number", nullable = false, length = 60, unique = true)
    private String kitNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "membership_id", nullable = false)
    private CustomerMembership customerMembership;

    @Enumerated(EnumType.STRING)
    @Column(name = "kit_status", nullable = false)
    private KitStatus kitStatus = KitStatus.NOT_PREPARED;

    @Column(name = "total_items", nullable = false)
    private int totalItems = 0;

    @Column(name = "delivery_partner", length = 150)
    private String deliveryPartner;

    @Column(name = "tracking_number", length = 150)
    private String trackingNumber;

    @Column(name = "dispatched_at")
    private LocalDateTime dispatchedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "delivery_notes", length = 1000)
    private String deliveryNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public MembershipKit() {
    }

    public Long getMembershipKitId() {
        return membershipKitId;
    }

    public String getKitNumber() {
        return kitNumber;
    }

    public void setKitNumber(String kitNumber) {
        this.kitNumber = kitNumber;
    }

    public CustomerMembership getCustomerMembership() {
        return customerMembership;
    }

    public void setCustomerMembership(CustomerMembership customerMembership) {
        this.customerMembership = customerMembership;
    }

    public KitStatus getKitStatus() {
        return kitStatus;
    }

    public void setKitStatus(KitStatus kitStatus) {
        this.kitStatus = kitStatus;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public String getDeliveryPartner() {
        return deliveryPartner;
    }

    public void setDeliveryPartner(String deliveryPartner) {
        this.deliveryPartner = deliveryPartner;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public LocalDateTime getDispatchedAt() {
        return dispatchedAt;
    }

    public void setDispatchedAt(LocalDateTime dispatchedAt) {
        this.dispatchedAt = dispatchedAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
