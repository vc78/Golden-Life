package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.CreateAdjustmentRequest;
import com.goldenlife.backend.modules.inventory.dto.request.ReviewAdjustmentRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryAdjustmentResponse;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.enums.AdjustmentStatus;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

public interface InventoryAdjustmentService {

    InventoryAdjustmentResponse createAdjustment(CreateAdjustmentRequest request, User requestedBy);

    InventoryAdjustmentResponse approveAdjustment(Long adjustmentId, ReviewAdjustmentRequest request, User approver);

    InventoryAdjustmentResponse rejectAdjustment(Long adjustmentId, ReviewAdjustmentRequest request, User reviewer);

    InventoryAdjustmentResponse getAdjustment(Long adjustmentId);

    InventoryPagedResponse<InventoryAdjustmentResponse> searchAdjustments(
            Long warehouseId,
            Long variantId,
            AdjustmentStatus status,
            Pageable pageable
    );
}
