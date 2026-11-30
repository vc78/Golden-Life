package com.goldenlife.backend.modules.user.specification;

import com.goldenlife.backend.modules.user.dto.request.UserSearchFilterRequest;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> withFilter(UserSearchFilterRequest filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter == null) {
                return cb.conjunction();
            }

            if (filter.keyword() != null && !filter.keyword().isBlank()) {
                String pattern = "%" + filter.keyword().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(root.get("mobileNumber"), "%" + filter.keyword().trim() + "%")
                ));
            }

            if (filter.accountStatus() != null) {
                predicates.add(cb.equal(root.get("accountStatus"), filter.accountStatus()));
            }

            if (filter.registeredFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("createdAt"),
                        filter.registeredFrom().atStartOfDay()
                ));
            }

            if (filter.registeredTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("createdAt"),
                        filter.registeredTo().atTime(LocalTime.MAX)
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
