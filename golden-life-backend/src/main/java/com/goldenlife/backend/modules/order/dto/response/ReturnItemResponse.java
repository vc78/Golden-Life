package com.goldenlife.backend.modules.order.dto.response;

import com.goldenlife.backend.modules.order.enums.ReturnItemCondition;

import java.math.BigDecimal;

public record ReturnItemResponse(
        Long returnItemId,
        Long orderItemId,
        Long variantId,
        BigDecimal requestedQuantity,
        BigDecimal approvedQuantity,
        BigDecimal receivedQuantity,
        BigDecimal acceptedQuantity,
        BigDecimal rejectedQuantity,
        BigDecimal unitRefundAmount,
        ReturnItemCondition itemCondition,
        String inspectionNotes
) {
}
