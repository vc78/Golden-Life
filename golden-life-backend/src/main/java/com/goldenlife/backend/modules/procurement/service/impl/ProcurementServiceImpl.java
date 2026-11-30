package com.goldenlife.backend.modules.procurement.service.impl;

import com.goldenlife.backend.integration.contract.finance.FinancePostingContract;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.inventory.integration.ProcurementGoodsReceiptIntakeService;
import com.goldenlife.backend.modules.procurement.dto.*;
import com.goldenlife.backend.modules.procurement.entity.*;
import com.goldenlife.backend.modules.procurement.enums.*;
import com.goldenlife.backend.modules.procurement.exception.*;
import com.goldenlife.backend.modules.procurement.repository.*;
import com.goldenlife.backend.modules.procurement.service.ProcurementService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProcurementServiceImpl implements ProcurementService {

    private final SupplierRepository supplierRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final GoodsReceiptRepository goodsReceiptRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final ProcurementGoodsReceiptIntakeService inventoryIntakeService;
    private final ObjectProvider<FinancePostingContract> financePostingContractProvider;

    public ProcurementServiceImpl(
            SupplierRepository supplierRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            GoodsReceiptRepository goodsReceiptRepository,
            ProductVariantRepository variantRepository,
            UserRepository userRepository,
            ProcurementGoodsReceiptIntakeService inventoryIntakeService,
            ObjectProvider<FinancePostingContract> financePostingContractProvider
    ) {
        this.supplierRepository = supplierRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.goodsReceiptRepository = goodsReceiptRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
        this.inventoryIntakeService = inventoryIntakeService;
        this.financePostingContractProvider = financePostingContractProvider;
    }

    @Override
    @Transactional
    public SupplierResponse createSupplier(CreateSupplierRequest request) {
        String code = request.supplierCode().trim().toUpperCase();
        if (supplierRepository.existsBySupplierCodeIgnoreCase(code)) {
            throw new DuplicateSupplierException("Supplier code already exists: " + code);
        }
        Supplier supplier = new Supplier();
        supplier.setSupplierCode(code);
        supplier.setLegalName(request.legalName().trim());
        supplier.setDisplayName(request.displayName());
        supplier.setSupplierType(request.supplierType());
        supplier.setGstin(request.gstin());
        supplier.setPanNumber(request.panNumber());
        supplier.setContactPerson(request.contactPerson());
        supplier.setEmail(request.email());
        supplier.setPhone(request.phone().trim());
        supplier.setCity(request.city());
        supplier.setState(request.state());
        supplier.setPostalCode(request.postalCode());
        if (request.paymentTermsDays() != null) {
            supplier.setPaymentTermsDays(request.paymentTermsDays());
        }
        supplier.setSupplierStatus(SupplierStatus.ACTIVE);
        return toSupplierResponse(supplierRepository.save(supplier));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierResponse> listSuppliers(Pageable pageable) {
        return supplierRepository.findAll(pageable).map(this::toSupplierResponse);
    }

    @Override
    @Transactional
    public PurchaseOrderResponse createPurchaseOrder(CreatePurchaseOrderRequest request, Long actorUserId) {
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new SupplierNotFoundException("Supplier not found: " + request.supplierId()));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ProcurementValidationException("Actor user not found: " + actorUserId));

        PurchaseOrder po = new PurchaseOrder();
        po.setPoNumber("PO-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        po.setSupplier(supplier);
        po.setCreatedBy(actor);
        po.setOrderDate(LocalDate.now());
        po.setExpectedDeliveryDate(request.expectedDeliveryDate());
        po.setPurchaseOrderStatus(PurchaseOrderStatus.DRAFT);
        po.setNotes(request.notes());

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        for (CreatePurchaseOrderRequest.PurchaseOrderItemRequest itemReq : request.items()) {
            ProductVariant variant = variantRepository.findById(itemReq.variantId())
                    .orElseThrow(() -> new ProcurementValidationException("Variant not found: " + itemReq.variantId()));
            BigDecimal qty = itemReq.orderedQuantity();
            BigDecimal price = itemReq.unitPrice();
            BigDecimal taxRate = itemReq.taxRate() != null ? itemReq.taxRate() : BigDecimal.ZERO;
            BigDecimal lineBase = qty.multiply(price).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTax = lineBase.multiply(taxRate)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = lineBase.add(lineTax);

            PurchaseOrderItem item = new PurchaseOrderItem();
            item.setVariant(variant);
            item.setOrderedQuantity(qty.setScale(3, RoundingMode.HALF_UP));
            item.setUnitPrice(price.setScale(2, RoundingMode.HALF_UP));
            item.setTaxRate(taxRate.setScale(2, RoundingMode.HALF_UP));
            item.setTaxAmount(lineTax);
            item.setLineTotal(lineTotal);
            po.addItem(item);

            subtotal = subtotal.add(lineBase);
            totalTax = totalTax.add(lineTax);
        }

        po.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        po.setTaxAmount(totalTax.setScale(2, RoundingMode.HALF_UP));
        po.setTotalAmount(subtotal.add(totalTax).setScale(2, RoundingMode.HALF_UP));

        return toPoResponse(purchaseOrderRepository.save(po));
    }

    @Override
    @Transactional
    public PurchaseOrderResponse approvePurchaseOrder(Long purchaseOrderId, Long actorUserId) {
        PurchaseOrder po = purchaseOrderRepository.findById(purchaseOrderId)
                .orElseThrow(() -> new PurchaseOrderNotFoundException("Purchase order not found: " + purchaseOrderId));
        if (po.getPurchaseOrderStatus() != PurchaseOrderStatus.DRAFT
                && po.getPurchaseOrderStatus() != PurchaseOrderStatus.PENDING_APPROVAL) {
            throw new InvalidPurchaseOrderTransitionException(
                    "Purchase order cannot be approved from status: " + po.getPurchaseOrderStatus());
        }
        po.setPurchaseOrderStatus(PurchaseOrderStatus.APPROVED);
        return toPoResponse(purchaseOrderRepository.save(po));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponse> listPurchaseOrders(Pageable pageable) {
        return purchaseOrderRepository.findAll(pageable).map(this::toPoResponse);
    }

    @Override
    @Transactional
    public GoodsReceiptResponse receiveGoods(CreateGoodsReceiptRequest request, Long actorUserId) {
        PurchaseOrder po = purchaseOrderRepository.findById(request.purchaseOrderId())
                .orElseThrow(() -> new PurchaseOrderNotFoundException("Purchase order not found: " + request.purchaseOrderId()));
        if (po.getPurchaseOrderStatus() != PurchaseOrderStatus.APPROVED
                && po.getPurchaseOrderStatus() != PurchaseOrderStatus.SENT
                && po.getPurchaseOrderStatus() != PurchaseOrderStatus.CONFIRMED
                && po.getPurchaseOrderStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new InvalidPurchaseOrderTransitionException(
                    "Purchase order is not in a receivable status: " + po.getPurchaseOrderStatus());
        }
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ProcurementValidationException("Receiving user not found: " + actorUserId));

        GoodsReceipt grn = new GoodsReceipt();
        grn.setGrnNumber("GRN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        grn.setPurchaseOrder(po);
        grn.setSupplier(po.getSupplier());
        grn.setReceivedBy(actor);
        grn.setReceiptDate(LocalDateTime.now());
        grn.setSupplierDeliveryReference(request.supplierDeliveryReference());
        grn.setWarehouseNotes(request.warehouseNotes());
        grn.setReceivedStatus(GoodsReceiptStatus.ACCEPTED);

        BigDecimal totalAcceptedCost = BigDecimal.ZERO;
        List<ProcurementGoodsReceiptIntakeService.AcceptedReceiptItem> intakeItems = new ArrayList<>();

        for (CreateGoodsReceiptRequest.GoodsReceiptItemRequest reqItem : request.items()) {
            PurchaseOrderItem poItem = po.getItems().stream()
                    .filter(i -> i.getPoItemId().equals(reqItem.poItemId()))
                    .findFirst()
                    .orElseThrow(() -> new ProcurementValidationException("PO item not found: " + reqItem.poItemId()));

            if (reqItem.acceptedQuantity().compareTo(reqItem.deliveredQuantity()) > 0) {
                throw new GoodsReceiptQuantityExceededException("Accepted quantity cannot exceed delivered quantity");
            }
            if (reqItem.acceptedQuantity().compareTo(poItem.getRemainingQuantity()) > 0) {
                throw new GoodsReceiptQuantityExceededException("Accepted quantity exceeds remaining PO quantity");
            }

            GoodsReceiptItem grnItem = new GoodsReceiptItem();
            grnItem.setPurchaseOrderItem(poItem);
            grnItem.setVariant(poItem.getVariant());
            grnItem.setDeliveredQuantity(reqItem.deliveredQuantity().setScale(3, RoundingMode.HALF_UP));
            grnItem.setAcceptedQuantity(reqItem.acceptedQuantity().setScale(3, RoundingMode.HALF_UP));
            grnItem.setRejectedQuantity(reqItem.deliveredQuantity().subtract(reqItem.acceptedQuantity()).setScale(3, RoundingMode.HALF_UP));
            grnItem.setBatchNumber(reqItem.batchNumber());
            grnItem.setManufacturingDate(reqItem.manufacturingDate());
            grnItem.setExpiryDate(reqItem.expiryDate());
            grn.addItem(grnItem);

            poItem.setReceivedQuantity(poItem.getReceivedQuantity().add(reqItem.acceptedQuantity()).setScale(3, RoundingMode.HALF_UP));
            totalAcceptedCost = totalAcceptedCost.add(
                    reqItem.acceptedQuantity().multiply(poItem.getUnitPrice()).setScale(2, RoundingMode.HALF_UP)
            );
        }

        boolean allReceived = po.getItems().stream()
                .allMatch(i -> i.getRemainingQuantity().compareTo(BigDecimal.ZERO) <= 0);
        po.setPurchaseOrderStatus(allReceived ? PurchaseOrderStatus.FULLY_RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
        purchaseOrderRepository.save(po);

        GoodsReceipt saved = goodsReceiptRepository.save(grn);

        for (GoodsReceiptItem grnItem : saved.getItems()) {
            if (grnItem.getAcceptedQuantity().compareTo(BigDecimal.ZERO) > 0) {
                intakeItems.add(new ProcurementGoodsReceiptIntakeService.AcceptedReceiptItem(
                        grnItem.getReceiptItemId(),
                        grnItem.getVariant().getVariantId(),
                        grnItem.getBatchNumber(),
                        grnItem.getManufacturingDate(),
                        grnItem.getExpiryDate(),
                        grnItem.getAcceptedQuantity(),
                        grnItem.getPurchaseOrderItem().getUnitPrice()
                ));
            }
        }
        if (!intakeItems.isEmpty()) {
            inventoryIntakeService.postAcceptedGoodsReceipt(
                    saved.getGoodsReceiptId(),
                    request.warehouseId(),
                    request.locationId(),
                    po.getSupplier().getSupplierId(),
                    actorUserId,
                    intakeItems
            );
        }

        FinancePostingContract finance = financePostingContractProvider.getIfAvailable();
        if (finance != null && totalAcceptedCost.compareTo(BigDecimal.ZERO) > 0) {
            finance.post(new FinancePostingContract.PostingRequest(
                    "grn-receipt:" + saved.getGoodsReceiptId(),
                    "procurement",
                    saved.getGrnNumber(),
                    "Goods receipt for PO " + po.getPoNumber(),
                    totalAcceptedCost,
                    totalAcceptedCost,
                    po.getCurrencyCode()
            ));
        }

        return new GoodsReceiptResponse(
                saved.getGoodsReceiptId(),
                saved.getGrnNumber(),
                po.getPurchaseOrderId(),
                po.getSupplier().getSupplierId(),
                saved.getReceivedStatus(),
                saved.getReceiptDate(),
                saved.getSupplierDeliveryReference()
        );
    }

    private SupplierResponse toSupplierResponse(Supplier s) {
        return new SupplierResponse(
                s.getSupplierId(),
                s.getSupplierCode(),
                s.getLegalName(),
                s.getDisplayName(),
                s.getSupplierType(),
                s.getSupplierStatus(),
                s.getPhone(),
                s.getEmail(),
                s.getGstin()
        );
    }

    private PurchaseOrderResponse toPoResponse(PurchaseOrder po) {
        return new PurchaseOrderResponse(
                po.getPurchaseOrderId(),
                po.getPoNumber(),
                po.getSupplier().getSupplierId(),
                po.getOrderDate(),
                po.getExpectedDeliveryDate(),
                po.getPurchaseOrderStatus(),
                po.getSubtotal(),
                po.getTaxAmount(),
                po.getTotalAmount()
        );
    }
}
