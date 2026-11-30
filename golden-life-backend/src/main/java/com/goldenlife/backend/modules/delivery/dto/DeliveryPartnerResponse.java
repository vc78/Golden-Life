package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerStatus;
import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerType;

public record DeliveryPartnerResponse(
        Long deliveryPartnerId,
        String partnerCode,
        String partnerName,
        DeliveryPartnerType partnerType,
        DeliveryPartnerStatus partnerStatus,
        String contactPerson,
        String contactPhone,
        String contactEmail
) {}
