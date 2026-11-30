package com.goldenlife.backend.modules.inventory.entity;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_stock")
public class InventoryStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inventory_stock_id")
    private Long inventoryStockId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private WarehouseLocation location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @Column(name = "total_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal totalQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "reserved_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal reservedQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "damaged_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal damagedQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "available_quantity", precision = 14, scale = 3, insertable = false, updatable = false)
    private BigDecimal availableQuantity;

    @Column(name = "last_stock_updated_at", insertable = false, updatable = false)
    private LocalDateTime lastStockUpdatedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Computes live available stock directly from total - reserved - damaged, ensuring
     * accuracy both in-memory before database reload and after generated-column persistence.
     */
    public BigDecimal computeAvailableQuantity() {
        BigDecimal total = totalQuantity != null ? totalQuantity : BigDecimal.ZERO;
        BigDecimal reserved = reservedQuantity != null ? reservedQuantity : BigDecimal.ZERO;
        BigDecimal damaged = damagedQuantity != null ? damagedQuantity : BigDecimal.ZERO;
        return total.subtract(reserved).subtract(damaged);
    }

    public Long getInventoryStockId() {
        return inventoryStockId;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public WarehouseLocation getLocation() {
        return location;
    }

    public void setLocation(WarehouseLocation location) {
        this.location = location;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public BigDecimal getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(BigDecimal totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public BigDecimal getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(BigDecimal reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public BigDecimal getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(BigDecimal damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }

    public BigDecimal getAvailableQuantity() {
        return availableQuantity != null ? availableQuantity : computeAvailableQuantity();
    }

    public LocalDateTime getLastStockUpdatedAt() {
        return lastStockUpdatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
