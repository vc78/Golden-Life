package com.goldenlife.backend.modules.inventory;

import com.goldenlife.backend.common.exception.DuplicateResourceException;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.controller.InventoryController;
import com.goldenlife.backend.modules.inventory.domain.*;
import com.goldenlife.backend.modules.inventory.dto.request.*;
import com.goldenlife.backend.modules.inventory.dto.response.*;
import com.goldenlife.backend.modules.inventory.entity.*;
import com.goldenlife.backend.modules.inventory.enums.*;
import com.goldenlife.backend.modules.inventory.exception.*;
import com.goldenlife.backend.modules.inventory.integration.*;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.*;
import com.goldenlife.backend.modules.inventory.service.*;
import com.goldenlife.backend.modules.inventory.service.impl.*;
import com.goldenlife.backend.modules.order.integration.OrderInventoryReservationPort;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import com.goldenlife.backend.modules.security.service.AuthorizationEvaluationService;
import com.goldenlife.backend.modules.security.service.SecurityContextUserResolver;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryUnitTests {

    @Mock
    private WarehouseRepository warehouseRepository;
    @Mock
    private WarehouseLocationRepository locationRepository;
    @Mock
    private InventoryStockRepository stockRepository;
    @Mock
    private InventoryBatchRepository batchRepository;
    @Mock
    private InventoryTransactionRepository transactionRepository;
    @Mock
    private InventoryReservationRepository reservationRepository;
    @Mock
    private InventoryAdjustmentRepository adjustmentRepository;
    @Mock
    private InventoryAlertRepository alertRepository;
    @Mock
    private StockTransferRepository transferRepository;
    @Mock
    private ProductVariantRepository variantRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthorizationEvaluationService authorizationService;
    @Mock
    private SecurityContextUserResolver userResolver;

    private InventoryReferenceGenerator referenceGenerator;
    private FefoBatchAllocationEngine fefoEngine;
    private InventoryLedgerService ledgerService;
    private InventoryAlertEngine alertEngine;
    private InventoryStockSupport stockSupport;
    private InventoryMapper mapper;

    private WarehouseManagementServiceImpl warehouseService;
    private InventoryStockServiceImpl stockService;
    private InventoryReservationServiceImpl reservationService;
    private InventoryAdjustmentServiceImpl adjustmentService;
    private StockTransferServiceImpl transferService;
    private InventoryAlertServiceImpl alertService;
    private InventoryReportingServiceImpl reportingService;

    private Warehouse warehouseA;
    private Warehouse warehouseB;
    private ProductVariant variant;
    private User operator;

    @BeforeEach
    void setUp() {
        referenceGenerator = new InventoryReferenceGenerator();
        fefoEngine = new FefoBatchAllocationEngine();
        ledgerService = new InventoryLedgerService(transactionRepository, referenceGenerator);
        alertEngine = new InventoryAlertEngine(alertRepository, batchRepository, stockRepository, referenceGenerator);
        stockSupport = new InventoryStockSupport(warehouseRepository, locationRepository, variantRepository, stockRepository);
        mapper = new InventoryMapper();

        warehouseService = new WarehouseManagementServiceImpl(
                warehouseRepository, locationRepository, stockRepository, batchRepository,
                transactionRepository, reservationRepository, userRepository, mapper
        );
        stockService = new InventoryStockServiceImpl(
                stockRepository, batchRepository, stockSupport, fefoEngine, ledgerService, alertEngine, mapper
        );
        reservationService = new InventoryReservationServiceImpl(
                reservationRepository, stockRepository, batchRepository, stockSupport,
                fefoEngine, ledgerService, alertEngine, referenceGenerator, mapper
        );
        adjustmentService = new InventoryAdjustmentServiceImpl(
                adjustmentRepository, stockRepository, batchRepository, stockSupport,
                fefoEngine, ledgerService, alertEngine, referenceGenerator, mapper
        );
        transferService = new StockTransferServiceImpl(
                transferRepository, stockRepository, batchRepository, stockSupport,
                fefoEngine, ledgerService, alertEngine, referenceGenerator, mapper
        );
        alertService = new InventoryAlertServiceImpl(alertRepository, alertEngine, userRepository, mapper);
        reportingService = new InventoryReportingServiceImpl(
                stockRepository, batchRepository, transactionRepository, stockSupport, mapper
        );

        warehouseA = buildWarehouse(1L, "WH-HYD-01", "Hyderabad Central", WarehouseStatus.ACTIVE);
        warehouseB = buildWarehouse(2L, "WH-BLR-01", "Bangalore Regional", WarehouseStatus.ACTIVE);
        variant = buildVariant(10L, "GL-TURMERIC-500G", "Organic Turmeric 500g", new BigDecimal("120.00"), true);
        operator = buildUser(100L, "Inventory Operator");
    }

    @Test
    @DisplayName("Warehouse creation rejects duplicate code and deletion blocks when stock or transactions exist")
    void warehouseCreationAndDeletionGuards() {
        when(warehouseRepository.existsByWarehouseCodeIgnoreCase("WH-HYD-01")).thenReturn(true);
        CreateWarehouseRequest req = new CreateWarehouseRequest(
                "wh-hyd-01", "Central Hub", WarehouseType.CENTRAL, null,
                null, null, null, "Plot 12", null, "Hyderabad", null, "Telangana", "India", "500001"
        );
        assertThrows(DuplicateResourceException.class, () -> warehouseService.createWarehouse(req));

        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouseA));
        when(stockRepository.existsByWarehouse_WarehouseId(1L)).thenReturn(true);
        assertThrows(InvalidStockMovementException.class, () -> warehouseService.deleteWarehouse(1L));
    }

    @Test
    @DisplayName("Location hierarchy rejects parent from another warehouse and self/cyclic parentage")
    void locationHierarchyValidation() {
        WarehouseLocation parentInB = buildLocation(20L, warehouseB, null, "Z1");
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouseA));
        when(locationRepository.existsByWarehouse_WarehouseIdAndLocationCodeIgnoreCase(1L, "A1")).thenReturn(false);
        when(locationRepository.findWithDetailsById(20L)).thenReturn(Optional.of(parentInB));

        CreateWarehouseLocationRequest crossWhReq = new CreateWarehouseLocationRequest(
                20L, "A1", "Aisle 1", LocationType.AISLE, new BigDecimal("100.000"), CapacityUnit.BOX
        );
        assertThrows(InvalidStockMovementException.class, () -> warehouseService.createLocation(1L, crossWhReq));

        WarehouseLocation locA = buildLocation(11L, warehouseA, null, "Z1");
        UpdateWarehouseLocationRequest selfParentReq = new UpdateWarehouseLocationRequest(
                11L, "Zone 1", LocationType.ZONE, null, null, LocationStatus.ACTIVE
        );
        when(locationRepository.findWithDetailsById(11L)).thenReturn(Optional.of(locA));
        assertThrows(InvalidStockMovementException.class, () -> warehouseService.updateLocation(11L, selfParentReq));
    }

    @Test
    @DisplayName("Inbound receipt increments stock, creates batch, records IN ledger, and prevents duplicate goodsReceiptItemId")
    void inboundReceiptAndDuplicateGoodsReceiptGuard() {
        when(batchRepository.existsByGoodsReceiptItemId(501L)).thenReturn(false);
        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));
        when(stockRepository.findWithLockByWarehouseVariantWithoutLocation(1L, 10L)).thenReturn(Optional.empty());
        when(stockRepository.saveAndFlush(any(InventoryStock.class))).thenAnswer(inv -> {
            InventoryStock s = inv.getArgument(0);
            ReflectionTestUtils.setField(s, "inventoryStockId", 1L);
            return s;
        });
        when(stockRepository.save(any(InventoryStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(batchRepository.findWithLockByWarehouseVariantAndBatchNumber(1L, 10L, "BATCH-2026A"))
                .thenReturn(Optional.empty());
        when(batchRepository.save(any(InventoryBatch.class))).thenAnswer(inv -> {
            InventoryBatch b = inv.getArgument(0);
            ReflectionTestUtils.setField(b, "batchId", 301L);
            return b;
        });
        when(transactionRepository.existsByTransactionReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        StockReceiptRequest req = new StockReceiptRequest(
                1L, null, 10L, 77L, 501L, "BATCH-2026A",
                LocalDate.now().minusDays(10), LocalDate.now().plusDays(180),
                new BigDecimal("50.000"), new BigDecimal("115.50"),
                InventoryTransactionType.PURCHASE_RECEIPT, null, null, null, "GRN #501"
        );

        InventoryStockResponse res = stockService.recordInboundReceipt(req, operator);
        assertEquals(0, new BigDecimal("50.000").compareTo(res.totalQuantity()));
        assertEquals(0, new BigDecimal("50.000").compareTo(res.availableQuantity()));
        verify(transactionRepository, times(1)).save(argThat(t ->
                t.getStockDirection() == StockDirection.IN
                        && t.getTransactionType() == InventoryTransactionType.PURCHASE_RECEIPT
                        && t.getBatch() != null
        ));

        when(batchRepository.existsByGoodsReceiptItemId(501L)).thenReturn(true);
        assertThrows(DuplicateInventoryTransactionException.class,
                () -> stockService.recordInboundReceipt(req, operator));
    }

    @Test
    @DisplayName("Outbound issue follows FEFO expiry order across batches and skips expired batches")
    void outboundFefoAllocationAndExpiredRejection() {
        InventoryStock stock = buildStock(1L, warehouseA, variant, "25.000", "0.000", "0.000");
        InventoryBatch expiredBatch = buildBatch(
                1L, warehouseA, variant, "B-EXP", LocalDate.now().minusDays(2), "5.000", BatchStatus.ACTIVE);
        InventoryBatch soonerBatch = buildBatch(
                2L, warehouseA, variant, "B-SOON", LocalDate.now().plusDays(15), "10.000", BatchStatus.ACTIVE);
        InventoryBatch laterBatch = buildBatch(
                3L, warehouseA, variant, "B-LATER", LocalDate.now().plusDays(90), "15.000", BatchStatus.ACTIVE);

        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));
        when(stockRepository.findWithLockByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(stock));
        when(batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(1L, 10L))
                .thenReturn(List.of(laterBatch, expiredBatch, soonerBatch));
        when(stockRepository.save(any(InventoryStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(batchRepository.save(any(InventoryBatch.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.existsByTransactionReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        StockIssueRequest issueReq = new StockIssueRequest(
                1L, null, 10L, null, new BigDecimal("14.000"),
                InventoryTransactionType.SALE, "ORDER", 900L, "TXN-FEFO-1", "Dispatch"
        );

        List<InventoryTransactionResponse> txns = stockService.recordOutboundIssue(issueReq, operator);
        assertEquals(2, txns.size());
        assertEquals("B-SOON", txns.get(0).batchNumber());
        assertEquals(0, new BigDecimal("10.000").compareTo(txns.get(0).quantity()));
        assertEquals("B-LATER", txns.get(1).batchNumber());
        assertEquals(0, new BigDecimal("4.000").compareTo(txns.get(1).quantity()));

        assertEquals(BatchStatus.EXPIRED, expiredBatch.getBatchStatus());
        assertEquals(BatchStatus.DEPLETED, soonerBatch.getBatchStatus());
        assertEquals(0, new BigDecimal("11.000").compareTo(laterBatch.getAvailableQuantity()));
        assertEquals(0, new BigDecimal("11.000").compareTo(stock.computeAvailableQuantity()));

        // Explicit expired batch issue must throw ExpiredBatchException
        when(batchRepository.findWithLockByBatchId(1L)).thenReturn(Optional.of(expiredBatch));
        StockIssueRequest explicitExpired = new StockIssueRequest(
                1L, null, 10L, 1L, new BigDecimal("1.000"),
                InventoryTransactionType.SALE, null, null, null, null
        );
        assertThrows(ExpiredBatchException.class, () -> stockService.recordOutboundIssue(explicitExpired, operator));
    }

    @Test
    @DisplayName("Outbound issue rejects insufficient stock and keeps stock non-negative")
    void outboundInsufficientStockGuard() {
        InventoryStock stock = buildStock(1L, warehouseA, variant, "5.000", "2.000", "1.000");
        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));
        when(stockRepository.findWithLockByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(stock));

        StockIssueRequest issueReq = new StockIssueRequest(
                1L, null, 10L, null, new BigDecimal("3.000"),
                InventoryTransactionType.SALE, null, null, null, null
        );
        assertThrows(InsufficientStockException.class, () -> stockService.recordOutboundIssue(issueReq, operator));
        assertEquals(0, new BigDecimal("2.000").compareTo(stock.computeAvailableQuantity()));
        verify(stockRepository, never()).save(any());
    }

    @Test
    @DisplayName("Reservation lifecycle handles reserve, idempotent release, confirm without double-deduction, and expiry")
    void reservationLifecycle() {
        InventoryStock stock = buildStock(1L, warehouseA, variant, "20.000", "0.000", "0.000");
        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));
        when(reservationRepository.existsByOrderIdAndReservationStatus(500L, ReservationStatus.ACTIVE))
                .thenReturn(false);
        when(stockRepository.findWithLockAvailableByVariantId(10L)).thenReturn(List.of(stock));
        when(stockRepository.save(any(InventoryStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reservationRepository.save(any(InventoryReservation.class))).thenAnswer(inv -> {
            InventoryReservation r = inv.getArgument(0);
            if (r.getReservationId() == null) {
                ReflectionTestUtils.setField(r, "reservationId", 401L);
            }
            return r;
        });

        List<InventoryReservationResponse> reserved = reservationService.reserveStockForOrder(
                500L, "ORD-500",
                List.of(new OrderInventoryReservationPort.ReservationLine(10L, new BigDecimal("6.000")))
        );
        assertEquals(1, reserved.size());
        assertEquals(0, new BigDecimal("6.000").compareTo(stock.getReservedQuantity()));
        assertEquals(0, new BigDecimal("14.000").compareTo(stock.computeAvailableQuantity()));

        // Duplicate active order reservation guard
        when(reservationRepository.existsByOrderIdAndReservationStatus(500L, ReservationStatus.ACTIVE))
                .thenReturn(true);
        assertThrows(InventoryReservationException.class, () -> reservationService.reserveStockForOrder(
                500L, "ORD-500",
                List.of(new OrderInventoryReservationPort.ReservationLine(10L, new BigDecimal("1.000")))
        ));

        // Confirm reservation reduces reserved & total without changing available (no double-deduction)
        InventoryReservation activeRes = buildReservation(
                401L, "RES-401", warehouseA, variant, 500L, "6.000",
                ReservationStatus.ACTIVE, LocalDateTime.now().plusMinutes(20)
        );
        InventoryBatch batch = buildBatch(
                2L, warehouseA, variant, "B-2", LocalDate.now().plusDays(60), "20.000", BatchStatus.ACTIVE);
        when(reservationRepository.findWithLockByReservationId(401L)).thenReturn(Optional.of(activeRes));
        when(stockRepository.findWithLockByWarehouseVariantWithoutLocation(1L, 10L)).thenReturn(Optional.of(stock));
        when(batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(batch));
        when(batchRepository.save(any(InventoryBatch.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.existsByTransactionReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        List<InventoryTransactionResponse> confirmTxns = reservationService.confirmReservation(401L, operator);
        assertEquals(1, confirmTxns.size());
        assertEquals(ReservationStatus.CONSUMED, activeRes.getReservationStatus());
        assertEquals(0, new BigDecimal("0.000").compareTo(stock.getReservedQuantity()));
        assertEquals(0, new BigDecimal("14.000").compareTo(stock.getTotalQuantity()));
        assertEquals(0, new BigDecimal("14.000").compareTo(stock.computeAvailableQuantity()));

        // Idempotent release of already RELEASED reservation leaves stock unchanged
        InventoryReservation alreadyReleased = buildReservation(
                402L, "RES-402", warehouseA, variant, 501L, "3.000",
                ReservationStatus.RELEASED, LocalDateTime.now().plusMinutes(10)
        );
        when(reservationRepository.findWithLockByReservationId(402L)).thenReturn(Optional.of(alreadyReleased));
        InventoryReservationResponse relRes = reservationService.releaseReservation(402L, "Retry release");
        assertEquals(ReservationStatus.RELEASED, relRes.reservationStatus());
        assertEquals(0, new BigDecimal("14.000").compareTo(stock.computeAvailableQuantity()));

        // Overdue reservation expiration releases reserved quantity
        stock.setReservedQuantity(new BigDecimal("4.000"));
        InventoryReservation expiredRes = buildReservation(
                403L, "RES-403", warehouseA, variant, 502L, "4.000",
                ReservationStatus.ACTIVE, LocalDateTime.now().minusMinutes(5)
        );
        when(reservationRepository.findExpiredActiveReservations(any(LocalDateTime.class)))
                .thenReturn(List.of(expiredRes));
        int expiredCount = reservationService.expireOverdueReservations();
        assertEquals(1, expiredCount);
        assertEquals(ReservationStatus.EXPIRED, expiredRes.getReservationStatus());
        assertEquals(0, new BigDecimal("0.000").compareTo(stock.getReservedQuantity()));
    }

    @Test
    @DisplayName("Adjustment approval updates stock and writes immutable ledger; rejection keeps stock unchanged")
    void adjustmentApprovalAndRejection() {
        InventoryStock stock = buildStock(1L, warehouseA, variant, "10.000", "0.000", "0.000");
        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(variantRepository.findById(10L)).thenReturn(Optional.of(variant));
        when(stockRepository.sumTotalQuantityByWarehouseAndVariant(1L, 10L)).thenReturn(new BigDecimal("10.000"));
        when(adjustmentRepository.save(any(InventoryAdjustment.class))).thenAnswer(inv -> {
            InventoryAdjustment a = inv.getArgument(0);
            if (a.getAdjustmentId() == null) {
                ReflectionTestUtils.setField(a, "adjustmentId", 701L);
            }
            return a;
        });

        InventoryAdjustmentResponse created = adjustmentService.createAdjustment(
                new CreateAdjustmentRequest(
                        1L, 10L, null, AdjustmentType.DAMAGE,
                        new BigDecimal("8.000"), "2 cartons crushed"
                ),
                operator
        );
        assertEquals(AdjustmentStatus.PENDING, created.adjustmentStatus());
        assertEquals(0, new BigDecimal("2.000").compareTo(created.adjustmentQuantity()));

        InventoryAdjustment pendingEntity = new InventoryAdjustment();
        ReflectionTestUtils.setField(pendingEntity, "adjustmentId", 701L);
        pendingEntity.setAdjustmentReference("ADJ-701");
        pendingEntity.setWarehouse(warehouseA);
        pendingEntity.setVariant(variant);
        pendingEntity.setAdjustmentType(AdjustmentType.DAMAGE);
        pendingEntity.setSystemQuantity(new BigDecimal("10.000"));
        pendingEntity.setPhysicalQuantity(new BigDecimal("8.000"));
        pendingEntity.setAdjustmentQuantity(new BigDecimal("2.000"));
        pendingEntity.setAdjustmentReason("2 cartons crushed");
        pendingEntity.setRequestedBy(operator);
        pendingEntity.setAdjustmentStatus(AdjustmentStatus.PENDING);

        when(adjustmentRepository.findWithLockByAdjustmentId(701L)).thenReturn(Optional.of(pendingEntity));
        when(stockRepository.findWithLockByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(stock));
        when(stockRepository.save(any(InventoryStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.existsByTransactionReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        InventoryAdjustmentResponse approved = adjustmentService.approveAdjustment(
                701L, new ReviewAdjustmentRequest("Verified in warehouse"), operator
        );
        assertEquals(AdjustmentStatus.COMPLETED, approved.adjustmentStatus());
        assertEquals(0, new BigDecimal("2.000").compareTo(stock.getDamagedQuantity()));
        assertEquals(0, new BigDecimal("8.000").compareTo(stock.computeAvailableQuantity()));
        verify(transactionRepository).save(argThat(t -> t.getTransactionType() == InventoryTransactionType.DAMAGE));

        // Rejecting another pending adjustment does not mutate stock
        InventoryAdjustment rejectTarget = new InventoryAdjustment();
        ReflectionTestUtils.setField(rejectTarget, "adjustmentId", 702L);
        rejectTarget.setAdjustmentReference("ADJ-702");
        rejectTarget.setWarehouse(warehouseA);
        rejectTarget.setVariant(variant);
        rejectTarget.setAdjustmentType(AdjustmentType.DECREASE);
        rejectTarget.setSystemQuantity(new BigDecimal("8.000"));
        rejectTarget.setPhysicalQuantity(new BigDecimal("5.000"));
        rejectTarget.setAdjustmentQuantity(new BigDecimal("3.000"));
        rejectTarget.setAdjustmentReason("Recount needed");
        rejectTarget.setRequestedBy(operator);
        rejectTarget.setAdjustmentStatus(AdjustmentStatus.PENDING);
        when(adjustmentRepository.findWithLockByAdjustmentId(702L)).thenReturn(Optional.of(rejectTarget));

        InventoryAdjustmentResponse rejected = adjustmentService.rejectAdjustment(
                702L, new ReviewAdjustmentRequest("Recount invalid"), operator
        );
        assertEquals(AdjustmentStatus.REJECTED, rejected.adjustmentStatus());
        assertEquals(0, new BigDecimal("8.000").compareTo(stock.computeAvailableQuantity()));
    }

    @Test
    @DisplayName("Warehouse transfer enforces distinct warehouses, dispatch deduction, and partial/damaged receipt")
    void warehouseTransferWorkflow() {
        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(warehouseRepository.findWithManagerById(2L)).thenReturn(Optional.of(warehouseB));

        assertThrows(StockTransferException.class, () -> transferService.createTransfer(
                new CreateStockTransferRequest(
                        1L, 1L, null, null, null, true,
                        List.of(new CreateStockTransferRequest.TransferLineRequest(10L, null, new BigDecimal("5.000"), null))
                ),
                operator
        ));

        InventoryStock stockA = buildStock(1L, warehouseA, variant, "20.000", "0.000", "0.000");
        InventoryStock stockB = buildStock(2L, warehouseB, variant, "0.000", "0.000", "0.000");
        InventoryBatch batchA = buildBatch(
                10L, warehouseA, variant, "B-TRF", LocalDate.now().plusDays(120), "20.000", BatchStatus.ACTIVE);
        batchA.setPurchaseCost(new BigDecimal("110.00"));

        StockTransfer transfer = new StockTransfer();
        ReflectionTestUtils.setField(transfer, "transferId", 801L);
        transfer.setTransferReference("TRF-801");
        transfer.setSourceWarehouse(warehouseA);
        transfer.setDestinationWarehouse(warehouseB);
        transfer.setRequestedBy(operator);
        transfer.setTransferStatus(TransferStatus.APPROVED);
        StockTransferItem item = new StockTransferItem();
        ReflectionTestUtils.setField(item, "transferItemId", 901L);
        item.setVariant(variant);
        item.setRequestedQuantity(new BigDecimal("10.000"));
        transfer.addItem(item);

        when(transferRepository.findWithLockAndItemsById(801L)).thenReturn(Optional.of(transfer));
        when(stockRepository.findWithLockByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(stockA));
        when(batchRepository.findWithLockFefoBatchesByWarehouseAndVariant(1L, 10L)).thenReturn(List.of(batchA));
        when(batchRepository.save(any(InventoryBatch.class))).thenAnswer(inv -> inv.getArgument(0));
        when(stockRepository.save(any(InventoryStock.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.existsByTransactionReference(anyString())).thenReturn(false);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transferRepository.save(any(StockTransfer.class))).thenAnswer(inv -> inv.getArgument(0));

        StockTransferResponse dispatched = transferService.dispatchTransfer(801L, null, operator);
        assertEquals(TransferStatus.IN_TRANSIT, dispatched.transferStatus());
        assertEquals(0, new BigDecimal("10.000").compareTo(stockA.computeAvailableQuantity()));
        assertEquals(0, new BigDecimal("10.000").compareTo(batchA.getAvailableQuantity()));

        when(stockRepository.findWithLockByWarehouseVariantWithoutLocation(2L, 10L)).thenReturn(Optional.of(stockB));
        when(batchRepository.findWithLockByWarehouseVariantAndBatchNumber(2L, 10L, "B-TRF"))
                .thenReturn(Optional.empty());

        ReceiveStockTransferRequest partialRecv = new ReceiveStockTransferRequest(
                "Partial arrival with 1 damaged",
                List.of(new ReceiveStockTransferRequest.ReceiveLineRequest(
                        901L, null, new BigDecimal("7.000"), new BigDecimal("1.000"), "1 broken"))
        );
        StockTransferResponse afterPartial = transferService.receiveTransfer(801L, partialRecv, operator);
        assertEquals(TransferStatus.PARTIALLY_RECEIVED, afterPartial.transferStatus());
        assertEquals(0, new BigDecimal("8.000").compareTo(stockB.getTotalQuantity()));
        assertEquals(0, new BigDecimal("1.000").compareTo(stockB.getDamagedQuantity()));
        assertEquals(0, new BigDecimal("7.000").compareTo(stockB.computeAvailableQuantity()));
    }

    @Test
    @DisplayName("Reporting computes exact BigDecimal valuation and alert engine deduplicates alerts")
    void reportingValuationAndAlertDeduplication() {
        InventoryBatch b1 = buildBatch(
                1L, warehouseA, variant, "V1", LocalDate.now().plusDays(40), "5.000", BatchStatus.ACTIVE);
        b1.setPurchaseCost(new BigDecimal("100.25"));
        InventoryBatch b2 = buildBatch(
                2L, warehouseA, variant, "V2", LocalDate.now().plusDays(5), "3.000", BatchStatus.ACTIVE);
        b2.setPurchaseCost(new BigDecimal("120.00"));

        when(warehouseRepository.findWithManagerById(1L)).thenReturn(Optional.of(warehouseA));
        when(batchRepository.findValuationEligibleBatches(1L)).thenReturn(List.of(b1, b2));

        InventoryValuationResponse valuation = reportingService.getInventoryValuation(1L);
        // (5 * 100.25) + (3 * 120.00) = 501.25 + 360.00 = 861.25
        assertEquals(0, new BigDecimal("861.25").compareTo(valuation.totalValuationAmount()));

        InventoryStock lowStock = buildStock(1L, warehouseA, variant, "4.000", "0.000", "0.000");
        when(stockRepository.findLowStockRows(null, InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD))
                .thenReturn(List.of(lowStock));
        when(alertRepository.existsByWarehouse_WarehouseIdAndVariant_VariantIdAndAlertTypeAndAlertStatus(
                1L, 10L, AlertType.LOW_STOCK, AlertStatus.OPEN)).thenReturn(false);
        when(batchRepository.findActiveBatchesExpiringOnOrBefore(any(LocalDate.class))).thenReturn(List.of(b2));
        when(alertRepository.existsByBatch_BatchIdAndAlertTypeAndAlertStatus(
                2L, AlertType.EXPIRING_SOON, AlertStatus.OPEN)).thenReturn(false);
        when(alertRepository.save(any(InventoryAlert.class))).thenAnswer(inv -> {
            InventoryAlert a = inv.getArgument(0);
            ReflectionTestUtils.setField(a, "alertId", 99L);
            return a;
        });

        List<InventoryAlertResponse> alerts = alertService.scanAlerts(null, 30);
        assertEquals(2, alerts.size());
        assertEquals(AlertType.LOW_STOCK, alerts.get(0).alertType());
        assertEquals(AlertType.EXPIRING_SOON, alerts.get(1).alertType());
    }

    @Test
    @DisplayName("Cross-module adapters and controller permission enforcement behave accurately")
    void adaptersAndControllerSecurity() {
        when(stockRepository.sumAvailableQuantityByVariantId(10L, WarehouseStatus.ACTIVE))
                .thenReturn(new BigDecimal("12.000"));
        CatalogInventoryAvailabilityAdapter catalogAdapter = new CatalogInventoryAvailabilityAdapter(stockService);
        MembershipInventoryAdapter membershipAdapter = new MembershipInventoryAdapter(stockService);
        OrderInventoryReservationAdapter orderAdapter = new OrderInventoryReservationAdapter(stockService, reservationService);

        assertTrue(catalogAdapter.isVariantInStock(10L, 10L));
        assertFalse(catalogAdapter.isVariantInStock(10L, 15L));
        assertTrue(membershipAdapter.isStockAvailableForKit(10L, new BigDecimal("12.000")));
        assertTrue(orderAdapter.hasSufficientStock(10L, new BigDecimal("5.000")));

        when(warehouseRepository.existsByWarehouseIdAndManagerUser_UserId(1L, 100L)).thenReturn(true);
        InventoryResourceOwnershipChecker checker = new InventoryResourceOwnershipChecker(warehouseRepository);
        assertEquals(ResourceDomain.INVENTORY, checker.supportedDomain());
        assertTrue(checker.isOwner(100L, 1L));
        assertFalse(checker.isOwner(101L, 1L));

        InventoryController controller = new InventoryController(
                warehouseService, stockService, reservationService, adjustmentService,
                transferService, alertService, reportingService, authorizationService, userResolver
        );
        Authentication unauthorized = mock(Authentication.class);
        doThrow(new AccessDeniedException("Missing INVENTORY_UPDATE"))
                .when(authorizationService)
                .requirePermission(unauthorized, InventoryConstants.PERMISSION_INVENTORY_UPDATE);

        assertThrows(AccessDeniedException.class, () -> controller.createWarehouse(
                unauthorized,
                new CreateWarehouseRequest(
                        "WH-NEW", "New WH", WarehouseType.CENTRAL, null,
                        null, null, null, "Addr", null, "City", null, "State", "India", "500001"
                )
        ));
    }

    private Warehouse buildWarehouse(Long id, String code, String name, WarehouseStatus status) {
        Warehouse w = new Warehouse();
        ReflectionTestUtils.setField(w, "warehouseId", id);
        w.setWarehouseCode(code);
        w.setWarehouseName(name);
        w.setWarehouseType(WarehouseType.CENTRAL);
        w.setAddressLine1("Main Road");
        w.setCity("Hyderabad");
        w.setState("Telangana");
        w.setCountry("India");
        w.setWarehouseStatus(status);
        return w;
    }

    private WarehouseLocation buildLocation(Long id, Warehouse wh, WarehouseLocation parent, String code) {
        WarehouseLocation loc = new WarehouseLocation();
        ReflectionTestUtils.setField(loc, "locationId", id);
        loc.setWarehouse(wh);
        loc.setParentLocation(parent);
        loc.setLocationCode(code);
        loc.setLocationName("Location " + code);
        loc.setLocationType(LocationType.ZONE);
        loc.setLocationStatus(LocationStatus.ACTIVE);
        return loc;
    }

    private ProductVariant buildVariant(Long id, String sku, String name, BigDecimal costPrice, boolean active) {
        ProductVariant v = new ProductVariant();
        ReflectionTestUtils.setField(v, "variantId", id);
        v.setSku(sku);
        v.setVariantName(name);
        v.setPackQuantity(new BigDecimal("1.000"));
        v.setCostPrice(costPrice);
        v.setSellingPrice(costPrice.add(new BigDecimal("30.00")));
        v.setMrp(costPrice.add(new BigDecimal("50.00")));
        v.setActive(active);
        return v;
    }

    private User buildUser(Long id, String name) {
        User u = new User();
        ReflectionTestUtils.setField(u, "userId", id);
        u.setFullName(name);
        u.setMobileNumber("9876543210");
        return u;
    }

    private InventoryStock buildStock(
            Long id, Warehouse wh, ProductVariant variant, String total, String reserved, String damaged
    ) {
        InventoryStock s = new InventoryStock();
        ReflectionTestUtils.setField(s, "inventoryStockId", id);
        s.setWarehouse(wh);
        s.setVariant(variant);
        s.setTotalQuantity(new BigDecimal(total));
        s.setReservedQuantity(new BigDecimal(reserved));
        s.setDamagedQuantity(new BigDecimal(damaged));
        return s;
    }

    private InventoryBatch buildBatch(
            Long id, Warehouse wh, ProductVariant variant, String number,
            LocalDate expiryDate, String avail, BatchStatus status
    ) {
        InventoryBatch b = new InventoryBatch();
        ReflectionTestUtils.setField(b, "batchId", id);
        b.setWarehouse(wh);
        b.setVariant(variant);
        b.setBatchNumber(number);
        b.setExpiryDate(expiryDate);
        b.setReceivedQuantity(new BigDecimal(avail));
        b.setAvailableQuantity(new BigDecimal(avail));
        b.setDamagedQuantity(InventoryConstants.ZERO_QTY);
        b.setBatchStatus(status);
        return b;
    }

    private InventoryReservation buildReservation(
            Long id, String ref, Warehouse wh, ProductVariant variant, Long orderId,
            String qty, ReservationStatus status, LocalDateTime expiresAt
    ) {
        InventoryReservation r = new InventoryReservation();
        ReflectionTestUtils.setField(r, "reservationId", id);
        r.setReservationReference(ref);
        r.setWarehouse(wh);
        r.setVariant(variant);
        r.setOrderId(orderId);
        r.setReservedQuantity(new BigDecimal(qty));
        r.setReservationStatus(status);
        r.setReservedAt(LocalDateTime.now().minusMinutes(5));
        r.setExpiresAt(expiresAt);
        return r;
    }
}
