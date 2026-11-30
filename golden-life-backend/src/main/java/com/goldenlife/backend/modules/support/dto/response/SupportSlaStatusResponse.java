package com.goldenlife.backend.modules.support.dto.response;

import java.time.LocalDateTime;

public record SupportSlaStatusResponse(boolean configured, LocalDateTime firstResponseDeadline,
        LocalDateTime resolutionDeadline, boolean responseMet, boolean resolutionMet, boolean overdue) {
}
