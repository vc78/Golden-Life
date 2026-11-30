package com.goldenlife.backend.modules.inventory.domain;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.entity.InventoryStock;
import com.goldenlife.backend.modules.inventory.entity.Warehouse;
import com.goldenlife.backend.modules.inventory.entity.WarehouseLocation;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.enums.LocationStatus;
import com.goldenlife.backend.modules.inventory.enums.WarehouseStatus;
import com.goldenlife.backend.modules.inventory.exception.*;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.repository.WarehouseLocationRepository;
import com.goldenlife.backend.modules.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Shared transactional lookup, pessimistic-lock acquisition, and invariant checks
 * reused across stock movements, reservations, adjustments, and transfers.
 */
@Component
public class InventoryStockSupport {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseLocationRepository locationRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryStockRepository stockRepository;

    public InventoryStockSupport(
            WarehouseRepository warehouseRepository,
            WarehouseLocationRepository locationRepository,
            ProductVariantRepository variantRepository,
            InventoryStockRepository stockRepository
    ) {
        this.warehouseRepository = warehouseRepository;
        this.locationRepository = locationRepository;
        this.variantRepository = variantRepository;
        this.stockRepository = stockRepository;
    }

    public Warehouse requireWarehouse(Long warehouseId) {
        return warehouseRepository.findWithManagerById(warehouseId)
                .orElseThrow(() -> new WarehouseNotFoundException("Warehouse not found: " + warehouseId));
    }

    public Warehouse requireActiveWarehouse(Long warehouseId) {
        Warehouse warehouse = requireWarehouse(warehouseId);
        if (warehouse.getWarehouseStatus() != WarehouseStatus.ACTIVE) {
            throw new InvalidStockMovementException(
                    "Warehouse " + warehouse.getWarehouseCode() + " is not active (status="
                            + warehouse.getWarehouseStatus() + ")"
            );
        }
        return warehouse;
    }

    public WarehouseLocation resolveOptionalActiveLocation(Warehouse warehouse, Long locationId) {
        if (locationId == null) {
            return null;
        }
        WarehouseLocation location = locationRepository.findWithDetailsById(locationId)
                .orElseThrow(() -> new WarehouseLocationNotFoundException(
                        "Warehouse location not found: " + locationId
                ));
        if (!location.getWarehouse().getWarehouseId().equals(warehouse.getWarehouseId())) {
            throw new InvalidStockMovementException(
                    "Location " + locationId + " does not belong to warehouse " + warehouse.getWarehouseCode()
            );
        }
        if (location.getLocationStatus() != LocationStatus.ACTIVE) {
            throw new InvalidStockMovementException(
                    "Location " + location.getLocationCode() + " is not active (status="
                            + location.getLocationStatus() + ")"
            );
        }
        return location;
    }

    public ProductVariant requireVariant(Long variantId) {
        return variantRepository.findById(variantId)
                .orElseThrow(() -> new InventoryNotFoundException("Product variant not found: " + variantId));
    }

    public ProductVariant requireActiveVariant(Long variantId) {
        ProductVariant variant = requireVariant(variantId);
        if (!variant.isActive()) {
            throw new InvalidStockMovementException(
                    "Product variant " + variant.getSku() + " is inactive and cannot receive stock movements"
            );
        }
        return variant;
    }

    public InventoryStock findOrCreateLockedStock(
            Warehouse warehouse,
            WarehouseLocation location,
            ProductVariant variant
    ) {
        Optional<InventoryStock> existing = location != null
                ? stockRepository.findWithLockByWarehouseVariantAndLocation(
                        warehouse.getWarehouseId(), variant.getVariantId(), location.getLocationId())
                : stockRepository.findWithLockByWarehouseVariantWithoutLocation(
                        warehouse.getWarehouseId(), variant.getVariantId());

        if (existing.isPresent()) {
            return existing.get();
        }

        InventoryStock created = new InventoryStock();
        created.setWarehouse(warehouse);
        created.setLocation(location);
        created.setVariant(variant);
        created.setTotalQuantity(BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP));
        created.setReservedQuantity(BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP));
        created.setDamagedQuantity(BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP));
        return stockRepository.saveAndFlush(created);
    }

    public List<InventoryStock> lockWarehouseVariantStocks(
            Warehouse warehouse,
            WarehouseLocation location,
            ProductVariant variant
    ) {
        if (location != null) {
            return stockRepository.findWithLockByWarehouseVariantAndLocation(
                            warehouse.getWarehouseId(), variant.getVariantId(), location.getLocationId())
                    .map(List::of)
                    .orElse(List.of());
        }
        return stockRepository.findWithLockByWarehouseAndVariant(
                warehouse.getWarehouseId(), variant.getVariantId());
    }

    public void validateStockInvariant(InventoryStock stock) {
        BigDecimal total = nonNullScaled(stock.getTotalQuantity());
        BigDecimal reserved = nonNullScaled(stock.getReservedQuantity());
        BigDecimal damaged = nonNullScaled(stock.getDamagedQuantity());
        if (total.compareTo(BigDecimal.ZERO) < 0
                || reserved.compareTo(BigDecimal.ZERO) < 0
                || damaged.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidStockMovementException("Stock quantities cannot be negative");
        }
        if (reserved.add(damaged).compareTo(total) > 0) {
            throw new InsufficientStockException(
                    "Reserved (" + reserved + ") + damaged (" + damaged + ") exceeds total stock (" + total + ")"
            );
        }
    }

    public void restoreBatchAvailableQuantity(InventoryBatch batch, BigDecimal quantity, LocalDate businessDate) {
        BigDecimal current = nonNullScaled(batch.getAvailableQuantity());
        BigDecimal updated = current.add(nonNullScaled(quantity));
        batch.setAvailableQuantity(updated);
        if (batch.getBatchStatus() == BatchStatus.DEPLETED
                && updated.compareTo(BigDecimal.ZERO) > 0
                && !batch.isExpiredOn(businessDate)) {
            batch.setBatchStatus(BatchStatus.ACTIVE);
        }
    }

    public BigDecimal nonNullScaled(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);
    }
}
