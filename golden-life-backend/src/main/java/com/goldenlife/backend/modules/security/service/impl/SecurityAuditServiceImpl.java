package com.goldenlife.backend.modules.security.service.impl;

import com.goldenlife.backend.modules.auth.entity.SecurityAuditLog;
import com.goldenlife.backend.modules.auth.enums.SecurityActionStatus;
import com.goldenlife.backend.modules.auth.enums.SecurityActionType;
import com.goldenlife.backend.modules.auth.repository.SecurityAuditLogRepository;
import com.goldenlife.backend.modules.security.constants.SecurityConstants;
import com.goldenlife.backend.modules.security.dto.response.PagedSecurityResponse;
import com.goldenlife.backend.modules.security.dto.response.SecurityAuditResponse;
import com.goldenlife.backend.modules.security.mapper.SecurityMapper;
import com.goldenlife.backend.modules.security.service.SecurityAuditService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SecurityAuditServiceImpl implements SecurityAuditService {

    private final SecurityAuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;
    private final SecurityMapper securityMapper;

    public SecurityAuditServiceImpl(
            SecurityAuditLogRepository auditLogRepository,
            UserRepository userRepository,
            EntityManager entityManager,
            SecurityMapper securityMapper
    ) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
        this.securityMapper = securityMapper;
    }

    @Override
    @Transactional
    public void recordEvent(
            Long actorUserId,
            SecurityActionType actionType,
            String resourceType,
            Long resourceId,
            String description,
            SecurityActionStatus status
    ) {
        persistAuditEntry(actorUserId, actionType, resourceType, resourceId, description, status);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordAccessDenied(Long userId, String resourceType, Long resourceId, String reason) {
        persistAuditEntry(
                userId,
                SecurityActionType.ACCESS_DENIED,
                resourceType,
                resourceId,
                reason,
                SecurityActionStatus.BLOCKED
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedSecurityResponse<SecurityAuditResponse> getAuditLogs(
            Long userId,
            SecurityActionType actionType,
            SecurityActionStatus actionStatus,
            Pageable pageable
    ) {
        int page = pageable != null ? Math.max(0, pageable.getPageNumber()) : 0;
        int size = pageable != null ? Math.min(Math.max(1, pageable.getPageSize()), SecurityConstants.MAX_PAGE_SIZE) : 20;
        PageRequest pageRequest = PageRequest.of(page, size);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<SecurityAuditLog> query = cb.createQuery(SecurityAuditLog.class);
        Root<SecurityAuditLog> root = query.from(SecurityAuditLog.class);
        List<Predicate> predicates = buildPredicates(cb, root, userId, actionType, actionStatus);
        query.where(predicates.toArray(Predicate[]::new));
        query.orderBy(cb.desc(root.get("occurredAt")), cb.desc(root.get("securityAuditLogId")));

        TypedQuery<SecurityAuditLog> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageRequest.getOffset());
        typedQuery.setMaxResults(pageRequest.getPageSize());
        List<SecurityAuditResponse> content = typedQuery.getResultList().stream()
                .map(securityMapper::toAuditResponse)
                .toList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<SecurityAuditLog> countRoot = countQuery.from(SecurityAuditLog.class);
        List<Predicate> countPredicates = buildPredicates(cb, countRoot, userId, actionType, actionStatus);
        countQuery.select(cb.count(countRoot)).where(countPredicates.toArray(Predicate[]::new));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        return securityMapper.toPagedResponse(new PageImpl<>(content, pageRequest, total));
    }

    private List<Predicate> buildPredicates(
            CriteriaBuilder cb,
            Root<SecurityAuditLog> root,
            Long userId,
            SecurityActionType actionType,
            SecurityActionStatus actionStatus
    ) {
        List<Predicate> predicates = new ArrayList<>();
        if (userId != null) {
            predicates.add(cb.equal(root.get("user").get("userId"), userId));
        }
        if (actionType != null) {
            predicates.add(cb.equal(root.get("actionType"), actionType));
        }
        if (actionStatus != null) {
            predicates.add(cb.equal(root.get("actionStatus"), actionStatus));
        }
        return predicates;
    }

    private void persistAuditEntry(
            Long actorUserId,
            SecurityActionType actionType,
            String resourceType,
            Long resourceId,
            String description,
            SecurityActionStatus status
    ) {
        User actor = actorUserId != null && userRepository.existsById(actorUserId)
                ? userRepository.getReferenceById(actorUserId)
                : null;

        SecurityAuditLog entry = new SecurityAuditLog();
        entry.setAuditReference("SEC-" + UUID.randomUUID());
        entry.setUser(actor);
        entry.setActionType(actionType);
        entry.setResourceType(truncate(resourceType, 100));
        entry.setResourceId(resourceId);
        entry.setActionDescription(truncate(description, 1000));
        entry.setActionStatus(status);
        entry.setOccurredAt(LocalDateTime.now());
        auditLogRepository.save(entry);
    }

    private String truncate(String val, int max) {
        if (val == null || val.length() <= max) {
            return val;
        }
        return val.substring(0, max);
    }
}
