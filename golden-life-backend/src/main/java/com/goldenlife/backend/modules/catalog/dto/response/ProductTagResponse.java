package com.goldenlife.backend.modules.catalog.dto.response;

public record ProductTagResponse(
        Long tagId,
        String tagName,
        String tagSlug,
        String tagDescription,
        boolean active
) {
}
