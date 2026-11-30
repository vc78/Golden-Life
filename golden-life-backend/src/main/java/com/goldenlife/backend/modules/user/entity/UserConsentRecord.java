package com.goldenlife.backend.modules.user.entity;

import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentStatus;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consent_management_records")
public class UserConsentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consent_record_id")
    private Long consentRecordId;

    @Column(name = "consent_reference", nullable = false, length = 100, unique = true)
    private String consentReference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_type", nullable = false)
    private ConsentType consentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_status", nullable = false)
    private ConsentStatus consentStatus = ConsentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_source", nullable = false)
    private ConsentSource consentSource = ConsentSource.API;

    @Column(name = "policy_version", length = 50)
    private String policyVersion;

    @Column(name = "consent_description", length = 1000)
    private String consentDescription;

    @Column(name = "consented_at")
    private LocalDateTime consentedAt;

    @Column(name = "withdrawn_at")
    private LocalDateTime withdrawnAt;

    @Column(name = "ip_address_hash", length = 128)
    private String ipAddressHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by")
    private User recordedBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public UserConsentRecord() {
    }

    public Long getConsentRecordId() {
        return consentRecordId;
    }

    public String getConsentReference() {
        return consentReference;
    }

    public void setConsentReference(String consentReference) {
        this.consentReference = consentReference;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ConsentType getConsentType() {
        return consentType;
    }

    public void setConsentType(ConsentType consentType) {
        this.consentType = consentType;
    }

    public ConsentStatus getConsentStatus() {
        return consentStatus;
    }

    public void setConsentStatus(ConsentStatus consentStatus) {
        this.consentStatus = consentStatus;
    }

    public ConsentSource getConsentSource() {
        return consentSource;
    }

    public void setConsentSource(ConsentSource consentSource) {
        this.consentSource = consentSource;
    }

    public String getPolicyVersion() {
        return policyVersion;
    }

    public void setPolicyVersion(String policyVersion) {
        this.policyVersion = policyVersion;
    }

    public String getConsentDescription() {
        return consentDescription;
    }

    public void setConsentDescription(String consentDescription) {
        this.consentDescription = consentDescription;
    }

    public LocalDateTime getConsentedAt() {
        return consentedAt;
    }

    public void setConsentedAt(LocalDateTime consentedAt) {
        this.consentedAt = consentedAt;
    }

    public LocalDateTime getWithdrawnAt() {
        return withdrawnAt;
    }

    public void setWithdrawnAt(LocalDateTime withdrawnAt) {
        this.withdrawnAt = withdrawnAt;
    }

    public String getIpAddressHash() {
        return ipAddressHash;
    }

    public void setIpAddressHash(String ipAddressHash) {
        this.ipAddressHash = ipAddressHash;
    }

    public User getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(User recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
