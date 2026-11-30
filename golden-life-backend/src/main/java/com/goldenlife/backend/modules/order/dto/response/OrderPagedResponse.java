package com.goldenlife.backend.modules.order.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record OrderPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> OrderPagedResponse<T> from(Page<T> page) {
        return new OrderPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
