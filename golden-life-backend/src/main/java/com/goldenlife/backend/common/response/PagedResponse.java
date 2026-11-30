package com.goldenlife.backend.common.response;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * Standard pagination response wrapper compatible with Spring Data {@link Page}.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean hasNext,
        boolean hasPrevious,
        String sortBy,
        String sortDirection
) {
    public static <T> PagedResponse<T> from(Page<T> pageData) {
        Sort.Order primaryOrder = pageData.getSort().stream().findFirst().orElse(null);
        String sortBy = primaryOrder != null ? primaryOrder.getProperty() : null;
        String sortDirection = primaryOrder != null ? primaryOrder.getDirection().name() : null;

        return new PagedResponse<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast(),
                pageData.hasNext(),
                pageData.hasPrevious(),
                sortBy,
                sortDirection
        );
    }
}
