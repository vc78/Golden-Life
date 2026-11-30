package com.goldenlife.backend.modules.procurement.dto;

import com.goldenlife.backend.modules.procurement.enums.SupplierStatus;
import com.goldenlife.backend.modules.procurement.enums.SupplierType;

public record SupplierResponse(
        Long supplierId,
        String supplierCode,
        String legalName,
        String displayName,
        SupplierType supplierType,
        SupplierStatus supplierStatus,
        String phone,
        String email,
        String gstin
) {}
