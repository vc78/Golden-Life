package com.goldenlife.backend.modules.inventory.domain;

import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.entity.InventoryAlert;
import com.goldenlife.backend.modules.inventory.entity.InventoryBatch;
import com.goldenlife.backend.modules.inventory.entity.InventoryStock;
import com.goldenlife.backend.modules.inventory.enums.AlertSeverity;
import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import com.goldenlife.backend.modules.inventory.enums.AlertType;
import com.goldenlife.backend.modules.inventory.enums.BatchStatus;
import com.goldenlife.backend.modules.inventory.repository.InventoryAlertRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryBatchRepository;
import com.goldenlife.backend.modules.inventory.repository.InventoryStockRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates deduplicated operational inventory alerts for stock depletion and batch expiry.
 */
@Component
public class InventoryAlertEngine {

    private final InventoryAlertRepository alertRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryStockRepository stockRepository;
    private final InventoryReferenceGenerator referenceGenerator;

    public InventoryAlertEngine(
            InventoryAlertRepository alertRepository,
            InventoryBatchRepository batchRepository,
            InventoryStockRepository stockRepository,
            InventoryReferenceGenerator referenceGenerator
    ) {
        this.alertRepository = alertRepository;
        this.batchRepository = batchRepository;
        this.stockRepository = stockRepository;
        this.referenceGenerator = referenceGenerator;
    }

    public List<InventoryAlert> evaluateStockThresholds(InventoryStock stock, BigDecimal threshold) {
        BigDecimal effectiveThreshold = threshold != null ? threshold : InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD;
        BigDecimal available = stock.computeAvailableQuantity();
        List<InventoryAlert> created = new ArrayList<>();

        if (available.compareTo(BigDecimal.ZERO) <= 0) {
            boolean exists = alertRepository.existsByWarehouse_WarehouseIdAndVariant_VariantIdAndAlertTypeAndAlertStatus(
                    stock.getWarehouse().getWarehouseId(),
                    stock.getVariant().getVariantId(),
                    AlertType.OUT_OF_STOCK,
                    AlertStatus.OPEN
            );
            if (!exists) {
                created.add(createStockAlert(
                        stock,
                        AlertType.OUT_OF_STOCK,
                        AlertSeverity.CRITICAL,
                        BigDecimal.ZERO.setScale(3),
                        available,
                        "SKU " + stock.getVariant().getSku() + " is out of stock in warehouse "
                                + stock.getWarehouse().getWarehouseCode()
                ));
            }
        } else if (available.compareTo(effectiveThreshold) <= 0) {
            boolean exists = alertRepository.existsByWarehouse_WarehouseIdAndVariant_VariantIdAndAlertTypeAndAlertStatus(
                    stock.getWarehouse().getWarehouseId(),
                    stock.getVariant().getVariantId(),
                    AlertType.LOW_STOCK,
                    AlertStatus.OPEN
            );
            if (!exists) {
                created.add(createStockAlert(
                        stock,
                        AlertType.LOW_STOCK,
                        AlertSeverity.HIGH,
                        effectiveThreshold,
                        available,
                        "SKU " + stock.getVariant().getSku() + " is below low-stock threshold ("
                                + available + " <= " + effectiveThreshold + ") in warehouse "
                                + stock.getWarehouse().getWarehouseCode()
                ));
            }
        }
        return created;
    }

    public List<InventoryAlert> scanLowStockAndExpiryAlerts(
            BigDecimal lowStockThreshold,
            int expiryWarningDays,
            LocalDate businessDate
    ) {
        BigDecimal threshold = lowStockThreshold != null ? lowStockThreshold : InventoryConstants.DEFAULT_LOW_STOCK_THRESHOLD;
        int warningDays = expiryWarningDays > 0 ? expiryWarningDays : InventoryConstants.DEFAULT_EXPIRY_WARNING_DAYS;

        List<InventoryAlert> generated = new ArrayList<>();
        for (InventoryStock stock : stockRepository.findLowStockRows(null, threshold)) {
            generated.addAll(evaluateStockThresholds(stock, threshold));
        }

        LocalDate cutoffDate = businessDate.plusDays(warningDays);
        List<InventoryBatch> candidateBatches = batchRepository.findActiveBatchesExpiringOnOrBefore(cutoffDate);
        for (InventoryBatch batch : candidateBatches) {
            if (batch.getExpiryDate().isBefore(businessDate)) {
                batch.setBatchStatus(BatchStatus.EXPIRED);
                batchRepository.save(batch);
                boolean exists = alertRepository.existsByBatch_BatchIdAndAlertTypeAndAlertStatus(
                        batch.getBatchId(), AlertType.EXPIRED, AlertStatus.OPEN
                );
                if (!exists) {
                    generated.add(createBatchAlert(
                            batch,
                            AlertType.EXPIRED,
                            AlertSeverity.CRITICAL,
                            "Batch " + batch.getBatchNumber() + " for SKU " + batch.getVariant().getSku()
                                    + " expired on " + batch.getExpiryDate()
                    ));
                }
            } else {
                boolean exists = alertRepository.existsByBatch_BatchIdAndAlertTypeAndAlertStatus(
                        batch.getBatchId(), AlertType.EXPIRING_SOON, AlertStatus.OPEN
                );
                if (!exists) {
                    AlertSeverity severity = !batch.getExpiryDate().isAfter(businessDate.plusDays(7))
                            ? AlertSeverity.HIGH
                            : AlertSeverity.MEDIUM;
                    generated.add(createBatchAlert(
                            batch,
                            AlertType.EXPIRING_SOON,
                            severity,
                            "Batch " + batch.getBatchNumber() + " for SKU " + batch.getVariant().getSku()
                                    + " expires on " + batch.getExpiryDate()
                    ));
                }
            }
        }
        return generated;
    }

    private InventoryAlert createStockAlert(
            InventoryStock stock,
            AlertType type,
            AlertSeverity severity,
            BigDecimal threshold,
            BigDecimal current,
            String message
    ) {
        InventoryAlert alert = new InventoryAlert();
        alert.setAlertReference(referenceGenerator.nextReference(InventoryConstants.ALT_REF_PREFIX));
        alert.setWarehouse(stock.getWarehouse());
        alert.setLocation(stock.getLocation());
        alert.setVariant(stock.getVariant());
        alert.setAlertType(type);
        alert.setAlertSeverity(severity);
        alert.setAlertMessage(message);
        alert.setThresholdQuantity(threshold);
        alert.setCurrentQuantity(current);
        alert.setAlertStatus(AlertStatus.OPEN);
        return alertRepository.save(alert);
    }

    private InventoryAlert createBatchAlert(
            InventoryBatch batch,
            AlertType type,
            AlertSeverity severity,
            String message
    ) {
        InventoryAlert alert = new InventoryAlert();
        alert.setAlertReference(referenceGenerator.nextReference(InventoryConstants.ALT_REF_PREFIX));
        alert.setWarehouse(batch.getWarehouse());
        alert.setLocation(batch.getLocation());
        alert.setVariant(batch.getVariant());
        alert.setBatch(batch);
        alert.setAlertType(type);
        alert.setAlertSeverity(severity);
        alert.setAlertMessage(message);
        alert.setCurrentQuantity(batch.getAvailableQuantity());
        alert.setAlertStatus(AlertStatus.OPEN);
        return alertRepository.save(alert);
    }
}
