package com.goldenlife.backend.modules.support.dto.response;

import java.util.List;

public record SupportPagedResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
        boolean hasNext) {
}
