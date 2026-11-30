package com.goldenlife.backend.modules.compliance.service.impl;

import com.goldenlife.backend.common.exception.ResourceNotFoundException;
import com.goldenlife.backend.integration.contract.compliance.ConsentVerificationContract;
import com.goldenlife.backend.modules.compliance.dto.ConsentResponse;
import com.goldenlife.backend.modules.compliance.dto.PrivacyRequestResponse;
import com.goldenlife.backend.modules.compliance.dto.RecordConsentRequest;
import com.goldenlife.backend.modules.compliance.dto.SubmitPrivacyRequest;
import com.goldenlife.backend.modules.compliance.entity.ComplianceAuditLog;
import com.goldenlife.backend.modules.compliance.entity.DataAccessRequest;
import com.goldenlife.backend.modules.compliance.enums.ComplianceAuditActionType;
import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestStatus;
import com.goldenlife.backend.modules.compliance.enums.VerificationStatus;
import com.goldenlife.backend.modules.compliance.repository.ComplianceAuditLogRepository;
import com.goldenlife.backend.modules.compliance.repository.DataAccessRequestRepository;
import com.goldenlife.backend.modules.compliance.service.ComplianceService;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserConsent;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import com.goldenlife.backend.modules.user.repository.UserConsentRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ComplianceServiceImpl implements ComplianceService, ConsentVerificationContract {

    private final UserConsentRepository consentRepository;
    private final UserRepository userRepository;
    private final DataAccessRequestRepository accessRequestRepository;
    private final ComplianceAuditLogRepository auditLogRepository;

    public ComplianceServiceImpl(
            UserConsentRepository consentRepository,
            UserRepository userRepository,
            DataAccessRequestRepository accessRequestRepository,
            ComplianceAuditLogRepository auditLogRepository
    ) {
        this.consentRepository = consentRepository;
        this.userRepository = userRepository;
        this.accessRequestRepository = accessRequestRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public ConsentResponse recordConsent(Long userId, RecordConsentRequest request, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        String version = request.consentVersion().trim();
        LocalDateTime now = LocalDateTime.now();

        UserConsent consent = consentRepository
                .findByUser_UserIdAndConsentTypeAndConsentVersion(userId, request.consentType(), version)
                .orElseGet(UserConsent::new);
        consent.setUser(user);
        consent.setConsentType(request.consentType());
        consent.setConsentVersion(version);
        consent.setAccepted(request.accepted());
        consent.setConsentedAt(now);
        consent.setWithdrawnAt(request.accepted() ? null : now);
        consent.setIpAddress(ipAddress);
        UserConsent saved = consentRepository.save(consent);

        recordAudit("CONSENT_" + (request.accepted() ? "GRANTED" : "WITHDRAWN")
                + " userId=" + userId + " type=" + request.consentType(), userId);

        return toConsentResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponse> getUserConsents(Long userId) {
        return consentRepository.findByUser_UserIdOrderByConsentedAtDesc(userId).stream()
                .map(this::toConsentResponse)
                .toList();
    }

    @Override
    @Transactional
    public PrivacyRequestResponse submitPrivacyRequest(Long userId, SubmitPrivacyRequest request) {
        DataAccessRequest dar = new DataAccessRequest();
        dar.setRequestReference("DSAR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        dar.setUserId(userId);
        dar.setRequestType(request.requestType());
        dar.setRequestDescription(request.description());
        dar.setVerificationStatus(VerificationStatus.VERIFIED);
        dar.setRequestStatus(DataAccessRequestStatus.SUBMITTED);
        dar.setSubmittedAt(LocalDateTime.now());
        dar.setCompletionDueDate(LocalDate.now().plusDays(30));

        DataAccessRequest saved = accessRequestRepository.save(dar);
        recordAudit("DSAR submitted ref=" + saved.getRequestReference() + " userId=" + userId, userId);
        return toPrivacyResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrivacyRequestResponse> getMyPrivacyRequests(Long userId, Pageable pageable) {
        return accessRequestRepository.findByUserIdOrderBySubmittedAtDesc(userId, pageable)
                .map(this::toPrivacyResponse);
    }

    @Override
    @Transactional
    public PrivacyRequestResponse reviewPrivacyRequest(
            Long requestId,
            DataAccessRequestStatus targetStatus,
            Long actorUserId,
            String notes
    ) {
        DataAccessRequest dar = accessRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Privacy request not found: " + requestId));
        dar.setRequestStatus(targetStatus);
        dar.setReviewedBy(actorUserId);
        dar.setReviewedAt(LocalDateTime.now());
        if (targetStatus == DataAccessRequestStatus.COMPLETED) {
            dar.setCompletedAt(LocalDateTime.now());
        } else if (targetStatus == DataAccessRequestStatus.REJECTED) {
            dar.setRejectionReason(notes);
        }
        DataAccessRequest saved = accessRequestRepository.save(dar);
        recordAudit("DSAR reviewed ref=" + saved.getRequestReference() + " status=" + targetStatus, actorUserId);
        return toPrivacyResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasValidConsent(ConsentRequest request) {
        ConsentType type;
        try {
            type = ConsentType.valueOf(request.consentPurpose().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return false;
        }
        return consentRepository.findByUser_UserIdOrderByConsentedAtDesc(request.customerId()).stream()
                .filter(c -> c.getConsentType() == type)
                .findFirst()
                .map(c -> c.isAccepted() && c.getWithdrawnAt() == null)
                .orElse(false);
    }

    private void recordAudit(String description, Long actorUserId) {
        ComplianceAuditLog log = new ComplianceAuditLog();
        log.setAuditReference("CMP-" + UUID.randomUUID().toString().substring(0, 14).toUpperCase());
        log.setActionType(ComplianceAuditActionType.OTHER);
        log.setActionDescription(description);
        log.setPerformedBy(actorUserId);
        log.setOccurredAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    private ConsentResponse toConsentResponse(UserConsent c) {
        return new ConsentResponse(
                c.getConsentId(),
                c.getUser().getUserId(),
                c.getConsentType(),
                c.getConsentVersion(),
                c.isAccepted(),
                c.getConsentedAt(),
                c.getWithdrawnAt()
        );
    }

    private PrivacyRequestResponse toPrivacyResponse(DataAccessRequest d) {
        return new PrivacyRequestResponse(
                d.getDataAccessRequestId(),
                d.getRequestReference(),
                d.getUserId(),
                d.getRequestType(),
                d.getVerificationStatus(),
                d.getRequestStatus(),
                d.getSubmittedAt()
        );
    }
}
