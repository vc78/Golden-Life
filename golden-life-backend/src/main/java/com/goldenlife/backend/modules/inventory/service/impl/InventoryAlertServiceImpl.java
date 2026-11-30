package com.goldenlife.backend.modules.inventory.service.impl;

import com.goldenlife.backend.modules.inventory.constants.InventoryConstants;
import com.goldenlife.backend.modules.inventory.domain.InventoryAlertEngine;
import com.goldenlife.backend.modules.inventory.dto.request.UpdateAlertStatusRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryAlertResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.entity.InventoryAlert;
import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import com.goldenlife.backend.modules.inventory.enums.AlertType;
import com.goldenlife.backend.modules.inventory.exception.InvalidStockMovementException;
import com.goldenlife.backend.modules.inventory.exception.InventoryAlertNotFoundException;
import com.goldenlife.backend.modules.inventory.mapper.InventoryMapper;
import com.goldenlife.backend.modules.inventory.repository.InventoryAlertRepository;
import com.goldenlife.backend.modules.inventory.service.InventoryAlertService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryAlertServiceImpl implements InventoryAlertService {

    private final InventoryAlertRepository alertRepository;
    private final InventoryAlertEngine alertEngine;
    private final UserRepository userRepository;
    private final InventoryMapper mapper;

    public InventoryAlertServiceImpl(
            InventoryAlertRepository alertRepository,
            InventoryAlertEngine alertEngine,
            UserRepository userRepository,
            InventoryMapper mapper
    ) {
        this.alertRepository = alertRepository;
        this.alertEngine = alertEngine;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public List<InventoryAlertResponse> scanAlerts(BigDecimal lowStockThreshold, Integer warningDays) {
        int effectiveDays = warningDays != null ? warningDays : InventoryConstants.DEFAULT_EXPIRY_WARNING_DAYS;
        return alertEngine.scanLowStockAndExpiryAlerts(lowStockThreshold, effectiveDays, LocalDate.now())
                .stream()
                .map(mapper::toAlertResponse)
                .toList();
    }

    @Override
    @Transactional
    public InventoryAlertResponse updateAlertStatus(Long alertId, UpdateAlertStatusRequest request, User actor) {
        InventoryAlert alert = alertRepository.findWithLockByAlertId(alertId)
                .orElseThrow(() -> new InventoryAlertNotFoundException("Inventory alert not found: " + alertId));

        if (request.alertStatus() == AlertStatus.OPEN) {
            throw new InvalidStockMovementException("Cannot transition alert back to OPEN");
        }

        if (request.assignedToUserId() != null) {
            User assignee = userRepository.findById(request.assignedToUserId())
                    .orElseThrow(() -> new InvalidStockMovementException(
                            "Assignee user not found: " + request.assignedToUserId()
                    ));
            alert.setAssignedTo(assignee);
        } else if (alert.getAssignedTo() == null) {
            alert.setAssignedTo(actor);
        }

        LocalDateTime now = LocalDateTime.now();
        alert.setAlertStatus(request.alertStatus());
        if (request.alertStatus() == AlertStatus.ACKNOWLEDGED && alert.getAcknowledgedAt() == null) {
            alert.setAcknowledgedAt(now);
        } else if ((request.alertStatus() == AlertStatus.RESOLVED || request.alertStatus() == AlertStatus.DISMISSED)
                && alert.getResolvedAt() == null) {
            alert.setResolvedAt(now);
        }

        return mapper.toAlertResponse(alertRepository.save(alert));
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryPagedResponse<InventoryAlertResponse> searchAlerts(
            Long warehouseId,
            AlertType alertType,
            AlertStatus alertStatus,
            Pageable pageable
    ) {
        Page<InventoryAlertResponse> page = alertRepository
                .searchAlerts(warehouseId, alertType, alertStatus, pageable)
                .map(mapper::toAlertResponse);
        return InventoryPagedResponse.from(page);
    }
}
