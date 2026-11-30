package com.goldenlife.backend.modules.compliance.dto;

import com.goldenlife.backend.modules.user.enums.ConsentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RecordConsentRequest(
        @NotNull ConsentType consentType,
        @NotBlank String consentVersion,
        boolean accepted
) {}
