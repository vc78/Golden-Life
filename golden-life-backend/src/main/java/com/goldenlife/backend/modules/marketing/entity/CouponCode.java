package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.CouponStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "coupon_codes")
public class CouponCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_code_id")
    private Long couponCodeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "coupon_code", nullable = false, length = 80, unique = true)
    private String couponCode;

    @Column(name = "coupon_description", length = 500)
    private String couponDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_status", nullable = false)
    private CouponStatus couponStatus = CouponStatus.ACTIVE;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "usage_limit_per_customer")
    private Integer usageLimitPerCustomer;

    @Column(name = "total_redemption_count", nullable = false)
    private int totalRedemptionCount = 0;

    @Column(name = "valid_from", nullable = false)
    private LocalDateTime validFrom;

    @Column(name = "valid_until", nullable = false)
    private LocalDateTime validUntil;

    @Column(name = "is_single_use", nullable = false)
    private boolean isSingleUse = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public CouponCode() {}

    public Long getCouponCodeId() { return couponCodeId; }

    public Promotion getPromotion() { return promotion; }
    public void setPromotion(Promotion promotion) { this.promotion = promotion; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public String getCouponDescription() { return couponDescription; }
    public void setCouponDescription(String couponDescription) { this.couponDescription = couponDescription; }

    public CouponStatus getCouponStatus() { return couponStatus; }
    public void setCouponStatus(CouponStatus couponStatus) { this.couponStatus = couponStatus; }

    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }

    public Integer getUsageLimitPerCustomer() { return usageLimitPerCustomer; }
    public void setUsageLimitPerCustomer(Integer usageLimitPerCustomer) { this.usageLimitPerCustomer = usageLimitPerCustomer; }

    public int getTotalRedemptionCount() { return totalRedemptionCount; }
    public void setTotalRedemptionCount(int totalRedemptionCount) { this.totalRedemptionCount = totalRedemptionCount; }

    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }

    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }

    public boolean isSingleUse() { return isSingleUse; }
    public void setSingleUse(boolean singleUse) { isSingleUse = singleUse; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
