package com.goldenlife.backend.modules.procurement.dto;

import com.goldenlife.backend.modules.procurement.enums.SupplierType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSupplierRequest(
        @NotBlank @Size(max = 30) String supplierCode,
        @NotBlank @Size(max = 200) String legalName,
        String displayName,
        @NotNull SupplierType supplierType,
        String gstin,
        String panNumber,
        String contactPerson,
        String email,
        @NotBlank @Size(max = 15) String phone,
        String city,
        String state,
        String postalCode,
        Short paymentTermsDays
) {}
