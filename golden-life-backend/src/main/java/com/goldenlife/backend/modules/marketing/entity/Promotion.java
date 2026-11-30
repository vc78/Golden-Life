package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.PromotionApplicableTo;
import com.goldenlife.backend.modules.marketing.enums.PromotionStatus;
import com.goldenlife.backend.modules.marketing.enums.PromotionType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotions")
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id")
    private Long promotionId;

    @Column(name = "promotion_name", nullable = false, length = 200)
    private String promotionName;

    @Column(name = "promotion_code", nullable = false, length = 60, unique = true)
    private String promotionCode;

    @Column(name = "promotion_description", columnDefinition = "TEXT")
    private String promotionDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "promotion_type", nullable = false)
    private PromotionType promotionType;

    @Column(name = "discount_value", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue = BigDecimal.ZERO;

    @Column(name = "maximum_discount_amount", precision = 12, scale = 2)
    private BigDecimal maximumDiscountAmount;

    @Column(name = "minimum_order_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minimumOrderAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "promotion_status", nullable = false)
    private PromotionStatus promotionStatus = PromotionStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "applicable_to", nullable = false)
    private PromotionApplicableTo applicableTo = PromotionApplicableTo.ALL_PRODUCTS;

    @Column(name = "usage_limit")
    private Integer usageLimit;

    @Column(name = "usage_limit_per_customer")
    private Integer usageLimitPerCustomer;

    @Column(name = "total_usage_count", nullable = false)
    private int totalUsageCount = 0;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Promotion() {}

    public Long getPromotionId() { return promotionId; }

    public String getPromotionName() { return promotionName; }
    public void setPromotionName(String promotionName) { this.promotionName = promotionName; }

    public String getPromotionCode() { return promotionCode; }
    public void setPromotionCode(String promotionCode) { this.promotionCode = promotionCode; }

    public String getPromotionDescription() { return promotionDescription; }
    public void setPromotionDescription(String promotionDescription) { this.promotionDescription = promotionDescription; }

    public PromotionType getPromotionType() { return promotionType; }
    public void setPromotionType(PromotionType promotionType) { this.promotionType = promotionType; }

    public BigDecimal getDiscountValue() { return discountValue; }
    public void setDiscountValue(BigDecimal discountValue) { this.discountValue = discountValue; }

    public BigDecimal getMaximumDiscountAmount() { return maximumDiscountAmount; }
    public void setMaximumDiscountAmount(BigDecimal maximumDiscountAmount) { this.maximumDiscountAmount = maximumDiscountAmount; }

    public BigDecimal getMinimumOrderAmount() { return minimumOrderAmount; }
    public void setMinimumOrderAmount(BigDecimal minimumOrderAmount) { this.minimumOrderAmount = minimumOrderAmount; }

    public PromotionStatus getPromotionStatus() { return promotionStatus; }
    public void setPromotionStatus(PromotionStatus promotionStatus) { this.promotionStatus = promotionStatus; }

    public PromotionApplicableTo getApplicableTo() { return applicableTo; }
    public void setApplicableTo(PromotionApplicableTo applicableTo) { this.applicableTo = applicableTo; }

    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }

    public Integer getUsageLimitPerCustomer() { return usageLimitPerCustomer; }
    public void setUsageLimitPerCustomer(Integer usageLimitPerCustomer) { this.usageLimitPerCustomer = usageLimitPerCustomer; }

    public int getTotalUsageCount() { return totalUsageCount; }
    public void setTotalUsageCount(int totalUsageCount) { this.totalUsageCount = totalUsageCount; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
