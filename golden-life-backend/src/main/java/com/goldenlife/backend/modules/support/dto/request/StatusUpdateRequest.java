package com.goldenlife.backend.modules.support.dto.request;

import com.goldenlife.backend.modules.support.enums.TicketStatus;
import jakarta.validation.constraints.*;

public record StatusUpdateRequest(@NotNull TicketStatus status, @Size(max = 1000) String reason) {
}
