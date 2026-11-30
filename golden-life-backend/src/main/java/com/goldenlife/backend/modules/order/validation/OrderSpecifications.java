package com.goldenlife.backend.modules.order.validation;

import com.goldenlife.backend.modules.order.dto.request.OrderSearchRequest;
import com.goldenlife.backend.modules.order.entity.OrderEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<OrderEntity> withSearchCriteria(OrderSearchRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter == null) {
                return cb.conjunction();
            }
            if (filter.userId() != null) {
                predicates.add(cb.equal(root.get("user").get("userId"), filter.userId()));
            }
            if (filter.orderNumber() != null && !filter.orderNumber().isBlank()) {
                String pattern = "%" + filter.orderNumber().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("orderNumber")), pattern));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("orderStatus"), filter.status()));
            }
            if (filter.orderType() != null) {
                predicates.add(cb.equal(root.get("orderType"), filter.orderType()));
            }
            if (filter.createdFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("placedAt"), filter.createdFrom()));
            }
            if (filter.createdTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("placedAt"), filter.createdTo()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
