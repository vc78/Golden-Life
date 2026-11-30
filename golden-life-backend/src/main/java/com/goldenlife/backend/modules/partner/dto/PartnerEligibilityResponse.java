package com.goldenlife.backend.modules.partner.dto;

public record PartnerEligibilityResponse(
        Long partnerId,
        String partnerCode,
        String partnerName,
        String partnerType,
        String status,
        boolean eligibleForServiceAssignments
) {}
