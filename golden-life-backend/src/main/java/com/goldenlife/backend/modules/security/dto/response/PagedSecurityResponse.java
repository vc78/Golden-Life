package com.goldenlife.backend.modules.security.dto.response;

import java.util.List;

public record PagedSecurityResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}
