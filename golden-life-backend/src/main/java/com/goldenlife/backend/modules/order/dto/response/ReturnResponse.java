package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.ReturnCategory;
import com.goldenlife.backend.modules.order.enums.ReturnMethod;
import com.goldenlife.backend.modules.order.enums.ReturnStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ReturnResponse(
        Long returnId,
        String returnReference,
        Long orderId,
        String orderNumber,
        ReturnCategory returnCategory,
        ReturnStatus returnStatus,
        ReturnMethod returnMethod,
        String returnReason,
        String customerNotes,
        String adminNotes,
        LocalDateTime requestedAt,
        LocalDateTime reviewedAt,
        LocalDateTime completedAt,
        List<ReturnItemResponse> items
) {
}
