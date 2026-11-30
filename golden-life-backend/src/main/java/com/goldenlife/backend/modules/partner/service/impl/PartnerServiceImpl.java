package com.goldenlife.backend.modules.partner.service.impl;

import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerStatus;
import com.goldenlife.backend.modules.delivery.service.DeliveryService;
import com.goldenlife.backend.modules.partner.dto.PartnerEligibilityResponse;
import com.goldenlife.backend.modules.partner.service.PartnerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartnerServiceImpl implements PartnerService {

    private final DeliveryService deliveryService;

    public PartnerServiceImpl(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PartnerEligibilityResponse> listEligibleDeliveryPartners(Pageable pageable) {
        return deliveryService.listPartners(pageable).map(p -> new PartnerEligibilityResponse(
                p.deliveryPartnerId(),
                p.partnerCode(),
                p.partnerName(),
                p.partnerType().name(),
                p.partnerStatus().name(),
                p.partnerStatus() == DeliveryPartnerStatus.ACTIVE
        ));
    }
}
