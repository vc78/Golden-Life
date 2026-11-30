package com.goldenlife.backend.modules.support.dto.response;

import com.goldenlife.backend.modules.support.enums.*;
import java.time.LocalDateTime;

public record SupportTicketResponse(Long ticketId, String ticketNumber, Long customerId, Long categoryId,
        String categoryName, Long orderId, Long membershipId, String subject, String description, TicketStatus status,
        TicketPriority priority, TicketSource source, LocalDateTime firstResponseAt, LocalDateTime resolvedAt,
        LocalDateTime closedAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
}
