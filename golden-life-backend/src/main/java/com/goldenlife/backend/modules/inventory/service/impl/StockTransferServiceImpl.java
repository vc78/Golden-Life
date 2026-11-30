package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.*;
import com.goldenlife.backend.modules.inventory.dto.request.CreateStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.request.DispatchStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.request.ReceiveStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.StockTransferResponse;
import com.goldenlife.backend.modules.inventory.entity.*;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.StockDirection;
import com.goldenlife.backend.modules.inventory.enums.TransferStatus;
import com.goldenlife.backend.modules.inventory.exception.InsufficientStockException;
import com.goldenlife.backend.modules.inventory.exception.InventoryBatchNotFoundException;
import com.goldenlife.backend.modules.inventory.exception.StockTransferException;
import com.goldenlife.backend.modules.inventory.exception.StockTransferNotFoundException;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import com.goldenlife.backend.modules.inventory.repository.StockTransferRepository;
import com.goldenlife.backend.modules.inventory.service.StockTransferService;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class StockTransferServiceImpl implements StockTransferService {

    private final StockTransferRepository transferRepository;
    private final InventoryStockRepository stockRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryStockSupport stockSupport;
    private final FefoBatchAllocationEngine fefoEngine;
    private final InventoryLedgerService ledgerService;
    private final InventoryAlertEngine alertEngine;
    private final InventoryReferenceGenerator referenceGenerator;
    private final InventoryMapper mapper;

    public StockTransferServiceImpl(
            StockTransferRepository transferRepository,
            InventoryStockRepository stockRepository,
            InventoryBatchRepository batchRepository,
            InventoryStockSupport stockSupport,
            FefoBatchAllocationEngine fefoEngine,
            InventoryLedgerService ledgerService,
            InventoryAlertEngine alertEngine,
            InventoryReferenceGenerator referenceGenerator,
            InventoryMapper mapper
    ) {
        this.transferRepository = transferRepository;
        this.stockRepository = stockRepository;
        this.batchRepository = batchRepository;
        this.stockSupport = stockSupport;
        this.fefoEngine = fefoEngine;
        this.ledgerService = ledgerService;
        this.alertEngine = alertEngine;
        this.referenceGenerator = referenceGenerator;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public StockTransferResponse createTransfer(CreateStockTransferRequest request, User requestedBy) {
        if (request.sourceWarehouseId().equals(request.destinationWarehouseId())) {
            throw new StockTransferException("Source and destination warehouses must be different");
        }
        Warehouse sourceWarehouse = stockSupport.requireActiveWarehouse(request.sourceWarehouseId());
        Warehouse destinationWarehouse = stockSupport.requireActiveWarehouse(request.destinationWarehouseId());

        StockTransfer transfer = new StockTransfer();
        transfer.setTransferReference(referenceGenerator.nextReference(InventoryConstants.TRF_REF_PREFIX));
        transfer.setSourceWarehouse(sourceWarehouse);
        transfer.setDestinationWarehouse(destinationWarehouse);
        transfer.setRequestedBy(requestedBy);
        transfer.setExpectedArrivalDate(request.expectedArrivalDate());
        transfer.setTransportReference(request.transportReference());
        transfer.setNotes(request.notes());
        transfer.setTransferStatus(Boolean.TRUE.equals(request.submitForApproval())
                ? TransferStatus.PENDING_APPROVAL
                : TransferStatus.DRAFT);

        for (CreateStockTransferRequest.TransferLineRequest line : request.items()) {
            ProductVariant variant = stockSupport.requireVariant(line.variantId());
            BigDecimal qty = fefoEngine.scaleQuantity(line.requestedQuantity());

            InventoryBatch sourceBatch = null;
            if (line.sourceBatchId() != null) {
                sourceBatch = batchRepository.findWithLockByBatchId(line.sourceBatchId())
                        .orElseThrow(() -> new InventoryBatchNotFoundException(
                                "Source batch not found: " + line.sourceBatchId()
                        ));
                if (!sourceBatch.getWarehouse().getWarehouseId().equals(sourceWarehouse.getWarehouseId())
                        || !sourceBatch.getVariant().getVariantId().equals(variant.getVariantId())) {
                    throw new StockTransferException("Source batch does not belong to source warehouse and variant");
                }
            }

            StockTransferItem item = new StockTransferItem();
            item.setVariant(variant);
            item.setSourceBatch(sourceBatch);
            item.setRequestedQuantity(qty);
            item.setDispatchedQuantity(InventoryConstants.ZERO_QTY);
            item.setReceivedQuantity(InventoryConstants.ZERO_QTY);
            item.setDamagedQuantity(InventoryConstants.ZERO_QTY);
            item.setItemNotes(line.itemNotes());
            transfer.addItem(item);
        }

        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public StockTransferResponse approveTransfer(Long transferId, User approver) {
        StockTransfer transfer = transferRepository.findWithLockAndItemsById(transferId)
                .orElseThrow(() -> new StockTransferNotFoundException("Stock transfer not found: " + transferId));

        if (transfer.getTransferStatus() != TransferStatus.DRAFT
                && transfer.getTransferStatus() != TransferStatus.PENDING_APPROVAL) {
            throw new StockTransferException(
                    "Transfer " + transfer.getTransferReference()
                            + " cannot be approved in status " + transfer.getTransferStatus()
            );
        }

        transfer.setApprovedBy(approver);
        transfer.setTransferStatus(TransferStatus.APPROVED);
        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public StockTransferResponse dispatchTransfer(
            Long transferId,
            DispatchStockTransferRequest request,
            User dispatcher
    ) {
        StockTransfer transfer = transferRepository.findWithLockAndItemsById(transferId)
                .orElseThrow(() -> new StockTransferNotFoundException("Stock transfer not found: " + transferId));

        if (transfer.getTransferStatus() != TransferStatus.APPROVED) {
            throw new StockTransferException(
                    "Only APPROVED transfers can be dispatched (current=" + transfer.getTransferStatus() + ")"
            );
        }

        Warehouse sourceWarehouse = stockSupport.requireActiveWarehouse(transfer.getSourceWarehouse().getWarehouseId());
        Map<Long, DispatchStockTransferRequest.DispatchLineRequest> overrides = (request != null && request.items() != null)
                ? request.items().stream().collect(Collectors.toMap(
                        DispatchStockTransferRequest.DispatchLineRequest::transferItemId,
                        Function.identity()))
                : Map.of();

        LocalDate today = LocalDate.now();
        for (StockTransferItem item : transfer.getItems()) {
            DispatchStockTransferRequest.DispatchLineRequest override = overrides.get(item.getTransferItemId());
            BigDecimal dispatchQty = override != null
                    ? fefoEngine.scaleQuantity(override.dispatchedQuantity())
                    : item.getRequestedQuantity();
            if (dispatchQty.compareTo(BigDecimal.ZERO) <= 0
                    || dispatchQty.compareTo(item.getRequestedQuantity()) > 0) {
                throw new StockTransferException(
                        "Dispatched quantity must be > 0 and <= requested quantity for variant "
                                + item.getVariant().getSku()
                );
            }

            List<InventoryStock> sourceStocks = stockSupport.lockWarehouseVariantStocks(
                    sourceWarehouse, null, item.getVariant()
            );
            BigDecimal available = sourceStocks.stream()
                    .map(InventoryStock::computeAvailableQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (available.compareTo(dispatchQty) < 0) {
                throw new InsufficientStockException(
                        "Insufficient source stock in warehouse " + sourceWarehouse.getWarehouseCode()
                                + " for variant " + item.getVariant().getSku()
                );
            }

            Long batchIdToUse = override != null && override.sourceBatchId() != null
                    ? override.sourceBatchId()
                    : (item.getSourceBatch() != null ? item.getSourceBatch().getBatchId() : null);

            InventoryBatch allocatedBatch = allocateSourceBatchForTransfer(
                    sourceWarehouse, item.getVariant(), batchIdToUse, dispatchQty, today
            );
            if (allocatedBatch != null) {
                batchRepository.save(allocatedBatch);
                item.setSourceBatch(allocatedBatch);
            }

            deductStockRows(sourceStocks, dispatchQty);
            item.setDispatchedQuantity(dispatchQty);
            if (override != null && override.itemNotes() != null) {
                item.setItemNotes(override.itemNotes());
            }

            BigDecimal unitCost = allocatedBatch != null && allocatedBatch.getPurchaseCost() != null
                    ? allocatedBatch.getPurchaseCost()
                    : item.getVariant().getCostPrice();

            ledgerService.recordTransaction(
                    null,
                    sourceWarehouse,
                    allocatedBatch != null ? allocatedBatch.getLocation() : null,
                    item.getVariant(),
                    allocatedBatch,
                    InventoryTransactionType.TRANSFER_OUT,
                    dispatchQty,
                    StockDirection.OUT,
                    InventoryConstants.REF_TYPE_STOCK_TRANSFER,
                    transfer.getTransferId(),
                    unitCost,
                    dispatcher,
                    "Dispatched to warehouse " + transfer.getDestinationWarehouse().getWarehouseCode()
            );

            for (InventoryStock stock : sourceStocks) {
                alertEngine.evaluateStockThresholds(stock, InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        transfer.setDispatchedBy(dispatcher);
        transfer.setTransferDate(now);
        if (request != null) {
            if (request.transportReference() != null && !request.transportReference().isBlank()) {
                transfer.setTransportReference(request.transportReference().trim());
            }
            if (request.notes() != null && !request.notes().isBlank()) {
                transfer.setNotes(request.notes().trim());
            }
        }
        if (transfer.getExpectedArrivalDate() != null && transfer.getExpectedArrivalDate().isBefore(now)) {
            transfer.setExpectedArrivalDate(now);
        }
        transfer.setTransferStatus(TransferStatus.IN_TRANSIT);

        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public StockTransferResponse receiveTransfer(
            Long transferId,
            ReceiveStockTransferRequest request,
            User receiver
    ) {
        StockTransfer transfer = transferRepository.findWithLockAndItemsById(transferId)
                .orElseThrow(() -> new StockTransferNotFoundException("Stock transfer not found: " + transferId));

        if (transfer.getTransferStatus() != TransferStatus.DISPATCHED
                && transfer.getTransferStatus() != TransferStatus.IN_TRANSIT
                && transfer.getTransferStatus() != TransferStatus.PARTIALLY_RECEIVED) {
            throw new StockTransferException(
                    "Transfer " + transfer.getTransferReference()
                            + " cannot be received in status " + transfer.getTransferStatus()
            );
        }

        Warehouse destinationWarehouse = stockSupport.requireActiveWarehouse(
                transfer.getDestinationWarehouse().getWarehouseId()
        );
        Map<Long, StockTransferItem> itemMap = transfer.getItems().stream()
                .collect(Collectors.toMap(StockTransferItem::getTransferItemId, Function.identity()));

        LocalDate today = LocalDate.now();
        for (ReceiveStockTransferRequest.ReceiveLineRequest line : request.items()) {
            StockTransferItem item = itemMap.get(line.transferItemId());
            if (item == null) {
                throw new StockTransferException("Transfer item not found on transfer: " + line.transferItemId());
            }

            BigDecimal recvDelta = fefoEngine.scaleQuantity(line.receivedQuantity());
            BigDecimal dmgDelta = line.damagedQuantity() != null
                    ? fefoEngine.scaleQuantity(line.damagedQuantity())
                    : InventoryConstants.ZERO_QTY;
            BigDecimal totalDelta = recvDelta.add(dmgDelta);

            BigDecimal newReceived = stockSupport.nonNullScaled(item.getReceivedQuantity()).add(recvDelta);
            BigDecimal newDamaged = stockSupport.nonNullScaled(item.getDamagedQuantity()).add(dmgDelta);
            if (newReceived.add(newDamaged).compareTo(item.getDispatchedQuantity()) > 0) {
                throw new StockTransferException(
                        "Total received + damaged (" + newReceived.add(newDamaged)
                                + ") exceeds dispatched quantity (" + item.getDispatchedQuantity() + ")"
                );
            }

            if (totalDelta.compareTo(BigDecimal.ZERO) > 0) {
                WarehouseLocation destLocation = stockSupport.resolveOptionalActiveLocation(
                        destinationWarehouse, line.destinationLocationId()
                );
                InventoryStock destStock = stockSupport.findOrCreateLockedStock(
                        destinationWarehouse, destLocation, item.getVariant()
                );
                destStock.setTotalQuantity(stockSupport.nonNullScaled(destStock.getTotalQuantity()).add(totalDelta));
                destStock.setDamagedQuantity(stockSupport.nonNullScaled(destStock.getDamagedQuantity()).add(dmgDelta));
                stockSupport.validateStockInvariant(destStock);
                stockRepository.save(destStock);

                InventoryBatch destBatch = upsertDestinationBatch(
                        destinationWarehouse, destLocation, item, recvDelta, dmgDelta, today
                );
                if (destBatch != null) {
                    item.setDestinationBatch(destBatch);
                }

                BigDecimal unitCost = item.getSourceBatch() != null && item.getSourceBatch().getPurchaseCost() != null
                        ? item.getSourceBatch().getPurchaseCost()
                        : item.getVariant().getCostPrice();

                ledgerService.recordTransaction(
                        null,
                        destinationWarehouse,
                        destLocation,
                        item.getVariant(),
                        destBatch,
                        InventoryTransactionType.TRANSFER_IN,
                        totalDelta,
                        StockDirection.IN,
                        InventoryConstants.REF_TYPE_STOCK_TRANSFER,
                        transfer.getTransferId(),
                        unitCost,
                        receiver,
                        "Received from warehouse " + transfer.getSourceWarehouse().getWarehouseCode()
                );
            }

            item.setReceivedQuantity(newReceived);
            item.setDamagedQuantity(newDamaged);
            if (line.itemNotes() != null && !line.itemNotes().isBlank()) {
                item.setItemNotes(line.itemNotes().trim());
            }
        }

        boolean fullyAccounted = transfer.getItems().stream()
                .allMatch(i -> i.getReceivedQuantity().add(i.getDamagedQuantity())
                        .compareTo(i.getDispatchedQuantity()) == 0);

        transfer.setReceivedBy(receiver);
        if (fullyAccounted) {
            transfer.setTransferStatus(TransferStatus.RECEIVED);
            transfer.setReceivedAt(LocalDateTime.now());
        } else {
            transfer.setTransferStatus(TransferStatus.PARTIALLY_RECEIVED);
        }
        if (request.notes() != null && !request.notes().isBlank()) {
            transfer.setNotes(request.notes().trim());
        }

        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional
    public StockTransferResponse cancelTransfer(Long transferId, String reason) {
        StockTransfer transfer = transferRepository.findWithLockAndItemsById(transferId)
                .orElseThrow(() -> new StockTransferNotFoundException("Stock transfer not found: " + transferId));

        if (transfer.getTransferStatus() != TransferStatus.DRAFT
                && transfer.getTransferStatus() != TransferStatus.PENDING_APPROVAL
                && transfer.getTransferStatus() != TransferStatus.APPROVED) {
            throw new StockTransferException(
                    "Only DRAFT, PENDING_APPROVAL, or APPROVED transfers can be cancelled"
            );
        }
        transfer.setTransferStatus(TransferStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            transfer.setNotes(reason.trim());
        }
        return mapper.toTransferResponse(transferRepository.save(transfer));
    }

    @Override
    @Transactional(readOnly = true)
    public StockTransferResponse getTransfer(Long transferId) {
        StockTransfer transfer = transferRepository.findWithLockAndItemsById(transferId)
                .orElseThrow(() -> new StockTransferNotFoundException("Stock transfer not found: " + transferId));
        return mapper.toTransferResponse(transfer);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<StockTransferResponse> searchTransfers(
            Long sourceWarehouseId,
            Long destinationWarehouseId,
            TransferStatus status,
            Pageable pageable
    ) {
        Page<StockTransferResponse> page = transferRepository
                .searchTransfers(sourceWarehouseId, destinationWarehouseId, status, pageable)
                .map(mapper::toTransferResponse);
        return InventoryPagedResponse.from(page);
    }

    private InventoryBatch allocateSourceBatchForTransfer(
            Warehouse sourceWarehouse,
            ProductVariant variant,
            Long explicitBatchId,
            BigDecimal dispatchQty,
            LocalDate today
    ) {
        if (explicitBatchId != null) {
            InventoryBatch batch = batchRepository.findWithLockByBatchId(explicitBatchId)
                    .orElseThrow(() -> new InventoryBatchNotFoundException(
                            "Source batch not found: " + explicitBatchId
                    ));
            fefoEngine.allocateExplicitBatch(batch, dispatchQty, today);
            return batch;
        }
        List<InventoryBatch> batches = batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(
                sourceWarehouse.getWarehouseId(), variant.getVariantId()
        );
        if (batches.isEmpty()) {
            return null;
        }
        List<FefoBatchAllocationEngine.BatchAllocation> allocs = fefoEngine.allocateFefo(batches, dispatchQty, today);
        return allocs.isEmpty() ? null : allocs.get(0).batch();
    }

    private void deductStockRows(List<InventoryStock> stocks, BigDecimal qty) {
        BigDecimal remaining = qty;
        for (InventoryStock stock : stocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal available = stock.computeAvailableQuantity();
            if (available.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal take = remaining.min(available);
            stock.setTotalQuantity(stockSupport.nonNullScaled(stock.getTotalQuantity()).subtract(take));
            stockSupport.validateStockInvariant(stock);
            stockRepository.save(stock);
            remaining = remaining.subtract(take);
        }
    }

    private InventoryBatch upsertDestinationBatch(
            Warehouse destWarehouse,
            WarehouseLocation destLocation,
            StockTransferItem item,
            BigDecimal goodQty,
            BigDecimal damagedQty,
            LocalDate today
    ) {
        InventoryBatch sourceBatch = item.getSourceBatch();
        if (sourceBatch == null) {
            return null;
        }
        BigDecimal totalAdded = goodQty.add(damagedQty);
        return batchRepository.findWithLockByWarehouseVariantAndBatchNumber(
                        destWarehouse.getWarehouseId(),
                        item.getVariant().getVariantId(),
                        sourceBatch.getBatchNumber()
                )
                .map(existing -> {
                    existing.setReceivedQuantity(
                            stockSupport.nonNullScaled(existing.getReceivedQuantity()).add(totalAdded));
                    stockSupport.restoreBatchAvailableQuantity(existing, goodQty, today);
                    existing.setDamagedQuantity(
                            stockSupport.nonNullScaled(existing.getDamagedQuantity()).add(damagedQty));
                    return batchRepository.save(existing);
                })
                .orElseGet(() -> {
                    InventoryBatch created = new InventoryBatch();
                    created.setWarehouse(destWarehouse);
                    created.setLocation(destLocation);
                    created.setVariant(item.getVariant());
                    created.setSupplierId(sourceBatch.getSupplierId());
                    created.setBatchNumber(sourceBatch.getBatchNumber());
                    created.setManufacturingDate(sourceBatch.getManufacturingDate());
                    created.setExpiryDate(sourceBatch.getExpiryDate());
                    created.setReceivedQuantity(totalAdded);
                    created.setAvailableQuantity(goodQty);
                    created.setDamagedQuantity(damagedQty);
                    created.setPurchaseCost(sourceBatch.getPurchaseCost());
                    created.setBatchStatus(goodQty.compareTo(BigDecimal.ZERO) > 0
                            ? BatchStatus.ACTIVE
                            : BatchStatus.DEPLETED);
                    return batchRepository.save(created);
                });
    }
}
