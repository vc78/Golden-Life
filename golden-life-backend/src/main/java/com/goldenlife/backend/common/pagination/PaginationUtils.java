package com.goldenlife.backend.common.pagination;

import com.goldenlife.backend.common.constants.CommonConstants;
import com.goldenlife.backend.common.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Reusable pagination and safe sorting utility built on Spring Data {@link Pageable}.
 * Enforces page bounds, maximum page size, and an explicit sort-field whitelist.
 */
public final class PaginationUtils {

    private PaginationUtils() {
    }

    public static Pageable createPageable(
            Integer page,
            Integer size,
            String sortBy,
            String sortDirection,
            String defaultSortField,
            Set<String> allowedSortFields
    ) {
        int safePage = (page == null || page < 0) ? CommonConstants.DEFAULT_PAGE_NUMBER : page;
        int safeSize;
        if (size == null || size <= 0) {
            safeSize = CommonConstants.DEFAULT_PAGE_SIZE;
        } else {
            safeSize = Math.min(size, CommonConstants.MAX_PAGE_SIZE);
        }

        String resolvedSortField = (sortBy == null || sortBy.isBlank()) ? defaultSortField : sortBy.trim();
        if (allowedSortFields != null && !allowedSortFields.isEmpty() && !allowedSortFields.contains(resolvedSortField)) {
            throw new InvalidRequestException("Invalid sort field: '" + resolvedSortField + "'");
        }

        Sort.Direction direction = parseDirection(sortDirection);
        if (resolvedSortField == null || resolvedSortField.isBlank()) {
            return PageRequest.of(safePage, safeSize);
        }

        return PageRequest.of(safePage, safeSize, Sort.by(direction, resolvedSortField));
    }

    public static Pageable sanitize(Pageable pageable, String defaultSortField, Set<String> allowedSortFields) {
        if (pageable == null || pageable.isUnpaged()) {
            return createPageable(null, null, defaultSortField, CommonConstants.DEFAULT_SORT_DIRECTION,
                    defaultSortField, allowedSortFields);
        }
        Sort.Order firstOrder = pageable.getSort().stream().findFirst().orElse(null);
        String sortBy = firstOrder != null ? firstOrder.getProperty() : defaultSortField;
        String direction = firstOrder != null ? firstOrder.getDirection().name() : CommonConstants.DEFAULT_SORT_DIRECTION;

        return createPageable(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sortBy,
                direction,
                defaultSortField,
                allowedSortFields
        );
    }

    private static Sort.Direction parseDirection(String sortDirection) {
        if (sortDirection == null || sortDirection.isBlank()) {
            return Sort.Direction.fromString(CommonConstants.DEFAULT_SORT_DIRECTION);
        }
        try {
            return Sort.Direction.fromString(sortDirection.trim());
        } catch (IllegalArgumentException ex) {
            throw new InvalidRequestException("Invalid sort direction: '" + sortDirection + "'. Expected ASC or DESC");
        }
    }
}
