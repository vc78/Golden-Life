package com.goldenlife.backend.modules.inventory.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record InventoryPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> InventoryPagedResponse<T> from(Page<T> page) {
        return new InventoryPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
