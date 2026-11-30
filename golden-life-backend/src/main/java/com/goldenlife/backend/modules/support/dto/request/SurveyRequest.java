package com.goldenlife.backend.modules.support.dto.request;

import jakarta.validation.constraints.*;

public record SurveyRequest(@NotNull @Min(1) @Max(5) Short overallRating, @Min(1) @Max(5) Short agentSatisfactionRating,
        @Min(1) @Max(5) Short resolutionSatisfactionRating, @Min(1) @Max(5) Short responseTimeRating,
        @Size(max = 5000) String customerFeedback, Boolean wouldRecommend) {
}
