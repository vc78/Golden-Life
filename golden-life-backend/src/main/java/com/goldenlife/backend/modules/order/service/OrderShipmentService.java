package com.goldenlife.backend.modules.order.service;

import com.goldenlife.backend.modules.order.dto.request.CreateShipmentRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateShipmentStatusRequest;
import com.goldenlife.backend.modules.order.dto.response.ShipmentResponse;

import java.util.List;

public interface OrderShipmentService {

    ShipmentResponse createShipment(Long adminUserId, Long orderId, CreateShipmentRequest request);

    ShipmentResponse updateShipmentStatus(Long adminUserId, Long orderId, Long shipmentId, UpdateShipmentStatusRequest request);

    List<ShipmentResponse> getCustomerShipments(Long authenticatedUserId, Long orderId);

    List<ShipmentResponse> getAdminShipments(Long orderId);
}
