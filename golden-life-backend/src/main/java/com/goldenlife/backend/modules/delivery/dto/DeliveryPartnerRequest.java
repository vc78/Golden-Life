package com.goldenlife.backend.modules.delivery.dto;

import com.goldenlife.backend.modules.delivery.enums.DeliveryPartnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DeliveryPartnerRequest(
        @NotBlank @Size(max = 50) String partnerCode,
        @NotBlank @Size(max = 150) String partnerName,
        @NotNull DeliveryPartnerType partnerType,
        String contactPerson,
        String contactPhone,
        String contactEmail
) {}
