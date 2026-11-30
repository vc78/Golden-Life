package com.goldenlife.backend.modules.support.dto.response;

import java.time.LocalDateTime;

public record SupportSurveyResponse(Long surveyId, Short overallRating, Short agentRating, Short resolutionRating,
        Short responseTimeRating, String feedback, Boolean wouldRecommend, LocalDateTime submittedAt) {
}
