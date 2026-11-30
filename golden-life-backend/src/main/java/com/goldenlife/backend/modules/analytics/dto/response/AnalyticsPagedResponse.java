package com.goldenlife.backend.modules.analytics.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record AnalyticsPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> AnalyticsPagedResponse<T> from(Page<T> page) {
        return new AnalyticsPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
