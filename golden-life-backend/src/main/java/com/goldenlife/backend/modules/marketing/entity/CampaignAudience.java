package com.goldenlife.backend.modules.marketing.entity;

import com.goldenlife.backend.modules.marketing.enums.AudienceStatus;
import com.goldenlife.backend.modules.marketing.enums.AudienceType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "campaign_audiences")
public class CampaignAudience {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "campaign_audience_id")
    private Long campaignAudienceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "marketing_campaign_id", nullable = false)
    private MarketingCampaign campaign;

    @Column(name = "audience_name", nullable = false, length = 150)
    private String audienceName;

    @Column(name = "audience_description", length = 1000)
    private String audienceDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "audience_type", nullable = false)
    private AudienceType audienceType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "audience_criteria", columnDefinition = "json")
    private Map<String, Object> audienceCriteria;

    @Column(name = "estimated_customer_count")
    private Integer estimatedCustomerCount;

    @Column(name = "actual_customer_count")
    private Integer actualCustomerCount;

    @Column(name = "consent_required", nullable = false)
    private boolean consentRequired = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "audience_status", nullable = false)
    private AudienceStatus audienceStatus = AudienceStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public CampaignAudience() {}

    public Long getCampaignAudienceId() { return campaignAudienceId; }

    public MarketingCampaign getCampaign() { return campaign; }
    public void setCampaign(MarketingCampaign campaign) { this.campaign = campaign; }

    public String getAudienceName() { return audienceName; }
    public void setAudienceName(String audienceName) { this.audienceName = audienceName; }

    public String getAudienceDescription() { return audienceDescription; }
    public void setAudienceDescription(String audienceDescription) { this.audienceDescription = audienceDescription; }

    public AudienceType getAudienceType() { return audienceType; }
    public void setAudienceType(AudienceType audienceType) { this.audienceType = audienceType; }

    public Map<String, Object> getAudienceCriteria() { return audienceCriteria; }
    public void setAudienceCriteria(Map<String, Object> audienceCriteria) { this.audienceCriteria = audienceCriteria; }

    public Integer getEstimatedCustomerCount() { return estimatedCustomerCount; }
    public void setEstimatedCustomerCount(Integer estimatedCustomerCount) { this.estimatedCustomerCount = estimatedCustomerCount; }

    public Integer getActualCustomerCount() { return actualCustomerCount; }
    public void setActualCustomerCount(Integer actualCustomerCount) { this.actualCustomerCount = actualCustomerCount; }

    public boolean isConsentRequired() { return consentRequired; }
    public void setConsentRequired(boolean consentRequired) { this.consentRequired = consentRequired; }

    public AudienceStatus getAudienceStatus() { return audienceStatus; }
    public void setAudienceStatus(AudienceStatus audienceStatus) { this.audienceStatus = audienceStatus; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
