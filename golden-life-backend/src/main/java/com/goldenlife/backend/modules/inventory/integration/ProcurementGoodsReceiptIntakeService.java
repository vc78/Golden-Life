package com.goldenlife.backend.modules.inventory.integration;

import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.dto.request.StockReceiptRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryStockResponse;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.exception.InvalidStockMovementException;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Integration boundary for receiving accepted Procurement goods receipt lines into Inventory.
 */
@Service
public class ProcurementGoodsReceiptIntakeService {

    private final InventoryStockService stockService;
    private final UserRepository userRepository;

    public ProcurementGoodsReceiptIntakeService(
            InventoryStockService stockService,
            UserRepository userRepository
    ) {
        this.stockService = stockService;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<InventoryStockResponse> postAcceptedGoodsReceipt(
            Long goodsReceiptId,
            Long warehouseId,
            Long locationId,
            Long supplierId,
            Long receivedByUserId,
            List<AcceptedReceiptItem> items
    ) {
        if (items == null || items.isEmpty()) {
            throw new InvalidStockMovementException("Goods receipt must contain at least one accepted item");
        }
        User actor = userRepository.findById(receivedByUserId)
                .orElseThrow(() -> new InvalidStockMovementException(
                        "Receiving user not found: " + receivedByUserId
                ));

        return items.stream()
                .map(item -> stockService.recordInboundReceipt(
                        new StockReceiptRequest(
                                warehouseId,
                                locationId,
                                item.variantId(),
                                supplierId,
                                item.receiptItemId(),
                                item.batchNumber(),
                                item.manufacturingDate(),
                                item.expiryDate(),
                                item.acceptedQuantity(),
                                item.unitCost(),
                                InventoryTransactionType.PURCHASE_RECEIPT,
                                InventoryConstants.REF_TYPE_GOODS_RECEIPT,
                                goodsReceiptId,
                                null,
                                "Goods Receipt #" + goodsReceiptId + " item #" + item.receiptItemId()
                        ),
                        actor
                ))
                .toList();
    }

    public record AcceptedReceiptItem(
            Long receiptItemId,
            Long variantId,
            String batchNumber,
            LocalDate manufacturingDate,
            LocalDate expiryDate,
            BigDecimal acceptedQuantity,
            BigDecimal unitCost
    ) {
    }
}
