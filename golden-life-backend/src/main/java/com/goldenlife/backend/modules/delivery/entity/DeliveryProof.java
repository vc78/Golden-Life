package com.goldenlife.backend.modules.delivery.entity;

import com.goldenlife.backend.modules.delivery.enums.ProofType;
import com.goldenlife.backend.modules.delivery.enums.ProofVerificationStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_proofs")
public class DeliveryProof {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_proof_id")
    private Long deliveryProofId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_assignment_id", nullable = false)
    private DeliveryAssignment deliveryAssignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_attempt_id")
    private DeliveryAttempt deliveryAttempt;

    @Enumerated(EnumType.STRING)
    @Column(name = "proof_type", nullable = false)
    private ProofType proofType;

    @Column(name = "proof_reference", length = 150)
    private String proofReference;

    @Column(name = "storage_url", length = 1000)
    private String storageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private ProofVerificationStatus verificationStatus = ProofVerificationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "captured_at", nullable = false)
    private LocalDateTime capturedAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verification_notes", length = 1000)
    private String verificationNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getDeliveryProofId() { return deliveryProofId; }
    public DeliveryAssignment getDeliveryAssignment() { return deliveryAssignment; }
    public void setDeliveryAssignment(DeliveryAssignment deliveryAssignment) { this.deliveryAssignment = deliveryAssignment; }
    public DeliveryAttempt getDeliveryAttempt() { return deliveryAttempt; }
    public void setDeliveryAttempt(DeliveryAttempt deliveryAttempt) { this.deliveryAttempt = deliveryAttempt; }
    public ProofType getProofType() { return proofType; }
    public void setProofType(ProofType proofType) { this.proofType = proofType; }
    public String getProofReference() { return proofReference; }
    public void setProofReference(String proofReference) { this.proofReference = proofReference; }
    public String getStorageUrl() { return storageUrl; }
    public void setStorageUrl(String storageUrl) { this.storageUrl = storageUrl; }
    public ProofVerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(ProofVerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public User getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(User verifiedBy) { this.verifiedBy = verifiedBy; }
    public LocalDateTime getCapturedAt() { return capturedAt; }
    public void setCapturedAt(LocalDateTime capturedAt) { this.capturedAt = capturedAt; }
    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }
    public String getVerificationNotes() { return verificationNotes; }
    public void setVerificationNotes(String verificationNotes) { this.verificationNotes = verificationNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
