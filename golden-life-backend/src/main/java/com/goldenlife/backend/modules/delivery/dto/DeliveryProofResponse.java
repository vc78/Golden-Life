package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.ProofType;
import com.goldenlife.backend.modules.delivery.enums.ProofVerificationStatus;

import java.time.LocalDateTime;

public record DeliveryProofResponse(
        Long deliveryProofId,
        Long deliveryAssignmentId,
        ProofType proofType,
        String proofReference,
        String storageUrl,
        ProofVerificationStatus verificationStatus,
        LocalDateTime capturedAt,
        LocalDateTime verifiedAt
) {}
