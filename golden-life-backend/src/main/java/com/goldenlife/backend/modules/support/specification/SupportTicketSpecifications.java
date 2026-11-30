package com.goldenlife.backend.modules.support.specification;

import com.goldenlife.backend.modules.support.entity.SupportTicket;
import com.goldenlife.backend.modules.support.enums.*;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDateTime;

public final class SupportTicketSpecifications {
    private SupportTicketSpecifications() {
    }

    public static Specification<SupportTicket> status(TicketStatus status) {
        return (root, q, b) -> status == null ? null : b.equal(root.get("status"), status);
    }

    public static Specification<SupportTicket> priority(TicketPriority priority) {
        return (root, q, b) -> priority == null ? null : b.equal(root.get("priority"), priority);
    }

    public static Specification<SupportTicket> category(Long categoryId) {
        return (root, q, b) -> categoryId == null ? null
                : b.equal(root.get("category").get("supportCategoryId"), categoryId);
    }

    public static Specification<SupportTicket> createdFrom(LocalDateTime from) {
        return (root, q, b) -> from == null ? null : b.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<SupportTicket> createdTo(LocalDateTime to) {
        return (root, q, b) -> to == null ? null : b.lessThanOrEqualTo(root.get("createdAt"), to);
    }

    public static Specification<SupportTicket> ownedBy(Long userId) {
        return (root, q, b) -> b.equal(root.get("user").get("userId"), userId);
    }
}
