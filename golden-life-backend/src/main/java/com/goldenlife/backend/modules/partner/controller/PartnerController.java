package com.goldenlife.backend.modules.partner.controller;

import com.goldenlife.backend.common.response.ApiResponse;
import com.goldenlife.backend.modules.partner.dto.PartnerEligibilityResponse;
import com.goldenlife.backend.modules.partner.service.PartnerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/partners")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ORDER_MANAGER','SERVICE_COORDINATOR')")
public class PartnerController {

    private final PartnerService partnerService;

    public PartnerController(PartnerService partnerService) {
        this.partnerService = partnerService;
    }

    @GetMapping("/eligible")
    public ResponseEntity<ApiResponse<Page<PartnerEligibilityResponse>>> listEligiblePartners(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Eligible partners retrieved",
                partnerService.listEligibleDeliveryPartners(pageable)
        ));
    }
}
