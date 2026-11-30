package com.goldenlife.backend.modules.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandRequest(

        @NotBlank(message = "Brand name is required")
        @Size(max = 150, message = "Brand name cannot exceed 150 characters")
        String brandName,

        @Size(max = 180, message = "Brand slug cannot exceed 180 characters")
        String brandSlug,

        String brandDescription,

        @Size(max = 500, message = "Brand logo URL cannot exceed 500 characters")
        String brandLogoUrl,

        @Size(max = 500, message = "Website URL cannot exceed 500 characters")
        String websiteUrl,

        @Size(max = 100, message = "Country of origin cannot exceed 100 characters")
        String countryOfOrigin,

        Boolean active
) {
}
