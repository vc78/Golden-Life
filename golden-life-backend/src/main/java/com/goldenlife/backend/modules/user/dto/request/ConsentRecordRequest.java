package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConsentRecordRequest(

        @NotNull(message = "Consent type is required")
        ConsentType consentType,

        @NotBlank(message = "Consent version is required")
        @Size(max = 30, message = "Consent version cannot exceed 30 characters")
        String consentVersion,

        @NotNull(message = "Acceptance status is required")
        Boolean accepted,

        ConsentSource consentSource,

        @Size(max = 1000, message = "Consent description cannot exceed 1000 characters")
        String consentDescription
) {
}
