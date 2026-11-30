package com.goldenlife.backend.modules.catalog.dto.response;

import java.util.List;

public record CatalogPagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
