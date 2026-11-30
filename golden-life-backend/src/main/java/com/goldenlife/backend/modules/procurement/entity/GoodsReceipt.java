package com.goldenlife.backend.modules.procurement.entity;

import com.goldenlife.backend.modules.procurement.enums.GoodsReceiptStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "goods_receipts")
public class GoodsReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goods_receipt_id")
    private Long goodsReceiptId;

    @Column(name = "grn_number", nullable = false, length = 40, unique = true)
    private String grnNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "received_by", nullable = false)
    private User receivedBy;

    @Column(name = "receipt_date", nullable = false)
    private LocalDateTime receiptDate;

    @Column(name = "supplier_delivery_reference", length = 100)
    private String supplierDeliveryReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "received_status", nullable = false)
    private GoodsReceiptStatus receivedStatus = GoodsReceiptStatus.DRAFT;

    @Column(name = "warehouse_notes", columnDefinition = "text")
    private String warehouseNotes;

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GoodsReceiptItem> items = new ArrayList<>();

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public void addItem(GoodsReceiptItem item) {
        items.add(item);
        item.setGoodsReceipt(this);
    }

    public Long getGoodsReceiptId() {
        return goodsReceiptId;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public PurchaseOrder getPurchaseOrder() {
        return purchaseOrder;
    }

    public void setPurchaseOrder(PurchaseOrder purchaseOrder) {
        this.purchaseOrder = purchaseOrder;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public User getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(User receivedBy) {
        this.receivedBy = receivedBy;
    }

    public LocalDateTime getReceiptDate() {
        return receiptDate;
    }

    public void setReceiptDate(LocalDateTime receiptDate) {
        this.receiptDate = receiptDate;
    }

    public String getSupplierDeliveryReference() {
        return supplierDeliveryReference;
    }

    public void setSupplierDeliveryReference(String supplierDeliveryReference) {
        this.supplierDeliveryReference = supplierDeliveryReference;
    }

    public GoodsReceiptStatus getReceivedStatus() {
        return receivedStatus;
    }

    public void setReceivedStatus(GoodsReceiptStatus receivedStatus) {
        this.receivedStatus = receivedStatus;
    }

    public String getWarehouseNotes() {
        return warehouseNotes;
    }

    public void setWarehouseNotes(String warehouseNotes) {
        this.warehouseNotes = warehouseNotes;
    }

    public List<GoodsReceiptItem> getItems() {
        return items;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
