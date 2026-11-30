package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.CancellationCategory;
import com.goldenlife.backend.modules.order.enums.CancellationStatus;

import java.time.LocalDateTime;

public record OrderCancellationResponse(
        Long cancellationId,
        String cancellationReference,
        Long orderId,
        String orderNumber,
        CancellationCategory cancellationCategory,
        CancellationStatus cancellationStatus,
        String cancellationReason,
        boolean refundRequired,
        LocalDateTime requestedAt,
        LocalDateTime reviewedAt,
        LocalDateTime processedAt,
        String adminNotes
) {
}
