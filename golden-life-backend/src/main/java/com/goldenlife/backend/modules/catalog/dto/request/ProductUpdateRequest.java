package com.goldenlife.backend.modules.catalog.dto.request;

import com.goldenlife.backend.modules.catalog.enums.ProductType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(

        Long categoryId,

        Long brandId,

        @Size(min = 1, max = 200, message = "Product name must be between 1 and 200 characters")
        String productName,

        @Size(min = 1, max = 220, message = "Product slug must be between 1 and 220 characters")
        String productSlug,

        String productDescription,

        @Size(max = 500, message = "Short description cannot exceed 500 characters")
        String productShortDescription,

        @Size(max = 200, message = "Manufacturer name cannot exceed 200 characters")
        String manufacturerName,

        ProductType productType,

        @DecimalMin(value = "0.00", message = "GST rate cannot be negative")
        @DecimalMax(value = "100.00", message = "GST rate cannot exceed 100")
        BigDecimal gstRate,

        @Size(max = 20, message = "HSN code cannot exceed 20 characters")
        String hsnCode,

        @Size(max = 100, message = "Country of origin cannot exceed 100 characters")
        String countryOfOrigin,

        Boolean returnable
) {
}
