package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.UpdateAlertStatusRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryAlertResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.enums.AlertStatus;
import com.goldenlife.backend.modules.inventory.enums.AlertType;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryAlertService {

    List<InventoryAlertResponse> scanAlerts(BigDecimal lowStockThreshold, Integer warningDays);

    InventoryAlertResponse updateAlertStatus(Long alertId, UpdateAlertStatusRequest request, User actor);

    InventoryPagedResponse<InventoryAlertResponse> searchAlerts(
            Long warehouseId,
            AlertType alertType,
            AlertStatus alertStatus,
            Pageable pageable
    );
}
