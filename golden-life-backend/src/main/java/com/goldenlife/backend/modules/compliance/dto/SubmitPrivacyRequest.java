package com.goldenlife.backend.modules.compliance.dto;

import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestType;
import jakarta.validation.constraints.NotNull;

public record SubmitPrivacyRequest(
        @NotNull DataAccessRequestType requestType,
        String description
) {}
