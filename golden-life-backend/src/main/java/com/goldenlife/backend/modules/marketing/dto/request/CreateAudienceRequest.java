package com.goldenlife.backend.modules.marketing.dto.request;

import com.goldenlife.backend.modules.marketing.enums.AudienceType;
import jakarta.validation.constraints.*;

import java.util.Map;

public record CreateAudienceRequest(
        @NotNull Long campaignId,
        @NotBlank @Size(max = 150) String audienceName,
        @Size(max = 1000) String audienceDescription,
        @NotNull AudienceType audienceType,
        Map<String, Object> audienceCriteria,
        boolean consentRequired
) {}
