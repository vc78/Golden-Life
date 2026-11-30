package com.goldenlife.backend.modules.user.dto.request;

import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConsentWithdrawRequest(

        @NotNull(message = "Consent type is required")
        ConsentType consentType,

        @NotBlank(message = "Consent version is required")
        @Size(max = 30, message = "Consent version cannot exceed 30 characters")
        String consentVersion,

        @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
        String reason,

        ConsentSource consentSource
) {
}
