package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductVariantRequest(

        @NotBlank(message = "SKU is required")
        @Size(max = 100, message = "SKU cannot exceed 100 characters")
        String sku,

        @Size(max = 100, message = "Barcode cannot exceed 100 characters")
        String barcode,

        @NotBlank(message = "Variant name is required")
        @Size(max = 150, message = "Variant name cannot exceed 150 characters")
        String variantName,

        @NotNull(message = "Pack quantity is required")
        @Positive(message = "Pack quantity must be greater than zero")
        BigDecimal packQuantity,

        @NotNull(message = "Unit of measure is required")
        UnitOfMeasure unitOfMeasure,

        @NotNull(message = "MRP is required")
        @DecimalMin(value = "0.00", message = "MRP cannot be negative")
        BigDecimal mrp,

        @NotNull(message = "Selling price is required")
        @DecimalMin(value = "0.00", message = "Selling price cannot be negative")
        BigDecimal sellingPrice,

        @DecimalMin(value = "0.00", message = "Cost price cannot be negative")
        BigDecimal costPrice,

        Boolean active,

        @Size(max = 255, message = "Price change reason cannot exceed 255 characters")
        String priceChangeReason
) {
}
