package com.goldenlife.backend.modules.catalog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductTagRequest(

        @NotBlank(message = "Tag name is required")
        @Size(max = 100, message = "Tag name cannot exceed 100 characters")
        String tagName,

        @Size(max = 120, message = "Tag slug cannot exceed 120 characters")
        String tagSlug,

        @Size(max = 255, message = "Tag description cannot exceed 255 characters")
        String tagDescription,

        Boolean active
) {
}
