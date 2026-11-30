package com.goldenlife.backend.modules.membership.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

public record MembershipPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> MembershipPagedResponse<T> from(Page<T> page) {
        return new MembershipPagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
