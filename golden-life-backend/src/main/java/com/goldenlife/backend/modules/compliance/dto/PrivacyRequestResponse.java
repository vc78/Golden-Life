package com.goldenlife.backend.modules.compliance.dto;

import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestStatus;
import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestType;
import com.goldenlife.backend.modules.compliance.enums.VerificationStatus;

import java.time.LocalDateTime;

public record PrivacyRequestResponse(
        Long dataAccessRequestId,
        String requestReference,
        Long userId,
        DataAccessRequestType requestType,
        VerificationStatus verificationStatus,
        DataAccessRequestStatus requestStatus,
        LocalDateTime submittedAt
) {}
