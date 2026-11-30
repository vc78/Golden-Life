package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.ProofType;
import com.goldenlife.backend.modules.delivery.enums.ProofVerificationStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SubmitDeliveryProofRequest(
        @NotNull ProofType proofType,
        String proofReference,
        String storageUrl,
        String verificationNotes
) {}
