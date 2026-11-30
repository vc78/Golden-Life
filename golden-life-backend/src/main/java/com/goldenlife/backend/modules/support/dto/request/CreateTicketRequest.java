package com.goldenlife.backend.modules.support.dto.request;

import com.goldenlife.backend.modules.support.enums.TicketPriority;
import com.goldenlife.backend.modules.support.enums.TicketSource;
import jakarta.validation.constraints.*;

public record CreateTicketRequest(@NotNull Long categoryId, @Size(max = 255) @NotBlank String subject,
        @NotBlank @Size(max = 10000) String description, TicketPriority priority, Long orderId, Long membershipId,
        TicketSource source, @Email @Size(max = 255) String customerEmail, @Size(max = 20) String customerPhone) {
}
