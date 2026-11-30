package com.goldenlife.backend.modules.procurement.service;

import com.goldenlife.backend.modules.procurement.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProcurementService {

    SupplierResponse createSupplier(CreateSupplierRequest request);

    Page<SupplierResponse> listSuppliers(Pageable pageable);

    PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest request, Long actorUserId);

    PurchaseOrderResponse approvePurchaseOrder(Long purchaseOrderId, Long actorUserId);

    Page<PurchaseOrderResponse> listPurchaseOrders(Pageable pageable);

    GoodsReceiptResponse receiveGoods(CreateGoodsReceiptRequest request, Long actorUserId);
}
