package com.goldenlife.backend.modules.inventory.service;

import com.goldenlife.backend.modules.inventory.dto.request.CreateStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.request.DispatchStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.request.ReceiveStockTransferRequest;
import com.goldenlife.backend.modules.inventory.dto.response.InventoryPagedResponse;
import com.goldenlife.backend.modules.inventory.dto.response.StockTransferResponse;
import com.goldenlife.backend.modules.inventory.enums.TransferStatus;
import com.goldenlife.backend.modules.user.entity.User;
import org.springframework.data.domain.Pageable;

public interface StockTransferService {

    StockTransferResponse createTransfer(CreateStockTransferRequest request, User requestedBy);

    StockTransferResponse approveTransfer(Long transferId, User approver);

    StockTransferResponse dispatchTransfer(Long transferId, DispatchStockTransferRequest request, User dispatcher);

    StockTransferResponse receiveTransfer(Long transferId, ReceiveStockTransferRequest request, User receiver);

    StockTransferResponse cancelTransfer(Long transferId, String reason);

    StockTransferResponse getTransfer(Long transferId);

    InventoryPagedResponse<StockTransferResponse> searchTransfers(
            Long sourceWarehouseId,
            Long destinationWarehouseId,
            TransferStatus status,
            Pageable pageable
    );
}
