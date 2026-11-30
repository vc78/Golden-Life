package com.goldenlife.backend.modules.inventory.domain;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.entity.InventoryTransaction;
import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.entity.WarehouseLocation;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import com.goldenlife.backend.modules.inventory.exception.DuplicateInventoryTransactionException;
import com.goldenlife.backend.modules.inventory.exception.InvalidStockMovementException;
import com.goldenlife.backend.modules.inventory.repository.InventoryTransactionRepository;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Enforces append-only inventory ledger recording and idempotent transaction reference rules.
 */
@Component
public class InventoryLedgerService {

    private final InventoryTransactionRepository transactionRepository;
    private final InventoryReferenceGenerator referenceGenerator;

    public InventoryLedgerService(
            InventoryTransactionRepository transactionRepository,
            InventoryReferenceGenerator referenceGenerator
    ) {
        this.transactionRepository = transactionRepository;
        this.referenceGenerator = referenceGenerator;
    }

    public InventoryTransaction recordTransaction(
            String requestedReference,
            Warehouse warehouse,
            WarehouseLocation location,
            ProductVariant variant,
            InventoryBatch batch,
            InventoryTransactionType transactionType,
            BigDecimal quantity,
            StockDirection stockDirection,
            String referenceType,
            Long referenceId,
            BigDecimal unitCost,
            User performedBy,
            String notes
    ) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidStockMovementException("Ledger transaction quantity must be greater than zero");
        }
        String reference = (requestedReference != null && !requestedReference.isBlank())
                ? requestedReference.trim()
                : referenceGenerator.nextReference(InventoryConstants.TXN_REF_PREFIX);

        if (transactionRepository.existsByTransactionReference(reference)) {
            throw new DuplicateInventoryTransactionException(
                    "Duplicate inventory transaction reference: " + reference
            );
        }

        InventoryTransaction txn = new InventoryTransaction();
        txn.setTransactionReference(reference);
        txn.setWarehouse(warehouse);
        txn.setLocation(location);
        txn.setVariant(variant);
        txn.setBatch(batch);
        txn.setTransactionType(transactionType);
        txn.setQuantity(quantity.setScale(3, RoundingMode.HALF_UP));
        txn.setStockDirection(stockDirection);
        txn.setReferenceType(referenceType);
        txn.setReferenceId(referenceId);
        txn.setUnitCost(unitCost != null ? unitCost.setScale(2, RoundingMode.HALF_UP) : null);
        txn.setPerformedBy(performedBy);
        txn.setTransactionNotes(notes != null && notes.length() > 500 ? notes.substring(0, 500) : notes);

        return transactionRepository.save(txn);
    }
}
