package com.goldenlife.backend.modules.procurement.dto;

import com.goldenlife.backend.modules.procurement.enums.GoodsReceiptStatus;

import java.time.LocalDateTime;

public record GoodsReceiptResponse(
        Long goodsReceiptId,
        String grnNumber,
        Long purchaseOrderId,
        Long supplierId,
        GoodsReceiptStatus status,
        LocalDateTime receiptDate,
        String supplierDeliveryReference
) {}
