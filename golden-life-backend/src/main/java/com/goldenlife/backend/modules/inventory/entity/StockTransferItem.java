package com.goldenlife.backend.modules.inventory.entity;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_transfer_items")
public class StockTransferItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_item_id")
    private Long transferItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transfer_id", nullable = false)
    private StockTransfer transfer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_batch_id")
    private InventoryBatch sourceBatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_batch_id")
    private InventoryBatch destinationBatch;

    @Column(name = "requested_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal requestedQuantity;

    @Column(name = "dispatched_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal dispatchedQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "received_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal receivedQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "damaged_quantity", nullable = false, precision = 14, scale = 3)
    private BigDecimal damagedQuantity = BigDecimal.ZERO.setScale(3);

    @Column(name = "item_notes", length = 500)
    private String itemNotes;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getTransferItemId() {
        return transferItemId;
    }

    public StockTransfer getTransfer() {
        return transfer;
    }

    public void setTransfer(StockTransfer transfer) {
        this.transfer = transfer;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public InventoryBatch getSourceBatch() {
        return sourceBatch;
    }

    public void setSourceBatch(InventoryBatch sourceBatch) {
        this.sourceBatch = sourceBatch;
    }

    public InventoryBatch getDestinationBatch() {
        return destinationBatch;
    }

    public void setDestinationBatch(InventoryBatch destinationBatch) {
        this.destinationBatch = destinationBatch;
    }

    public BigDecimal getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(BigDecimal requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public BigDecimal getDispatchedQuantity() {
        return dispatchedQuantity;
    }

    public void setDispatchedQuantity(BigDecimal dispatchedQuantity) {
        this.dispatchedQuantity = dispatchedQuantity;
    }

    public BigDecimal getReceivedQuantity() {
        return receivedQuantity;
    }

    public void setReceivedQuantity(BigDecimal receivedQuantity) {
        this.receivedQuantity = receivedQuantity;
    }

    public BigDecimal getDamagedQuantity() {
        return damagedQuantity;
    }

    public void setDamagedQuantity(BigDecimal damagedQuantity) {
        this.damagedQuantity = damagedQuantity;
    }

    public String getItemNotes() {
        return itemNotes;
    }

    public void setItemNotes(String itemNotes) {
        this.itemNotes = itemNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
