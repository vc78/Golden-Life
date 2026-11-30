package com.goldenlife.backend.modules.payment.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaymentPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> PaymentPagedResponse<T> from(Page<T> page) {
        return new PaymentPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
