package com.goldenlife.backend.modules.partner.service;

import com.goldenlife.backend.modules.partner.dto.PartnerEligibilityResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PartnerService {
    Page<PartnerEligibilityResponse> listEligibleDeliveryPartners(Pageable pageable);
}
