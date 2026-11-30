package com.goldenlife.backend.modules.user.service.impl;

import com.goldenlife.backend.modules.user.constants.UserConstants;
import com.goldenlife.backend.modules.user.dto.request.ConsentRecordRequest;
import com.goldenlife.backend.modules.user.dto.request.ConsentWithdrawRequest;
import com.goldenlife.backend.modules.user.dto.response.ConsentHistoryResponse;
import com.goldenlife.backend.modules.user.dto.response.ConsentResponse;
import com.goldenlife.backend.modules.user.entity.ConsentAuditLog;
import com.goldenlife.backend.modules.user.entity.User;
import com.goldenlife.backend.modules.user.entity.UserConsent;
import com.goldenlife.backend.modules.user.entity.UserConsentRecord;
import com.goldenlife.backend.modules.user.enums.ConsentActionType;
import com.goldenlife.backend.modules.user.enums.ConsentSource;
import com.goldenlife.backend.modules.user.enums.ConsentStatus;
import com.goldenlife.backend.modules.user.exception.InvalidUserOperationException;
import com.goldenlife.backend.modules.user.exception.UserNotFoundException;
import com.goldenlife.backend.modules.user.mapper.ConsentMapper;
import com.goldenlife.backend.modules.user.repository.ConsentAuditLogRepository;
import com.goldenlife.backend.modules.user.repository.UserConsentRecordRepository;
import com.goldenlife.backend.modules.user.repository.UserConsentRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.service.UserAuditService;
import com.goldenlife.backend.modules.user.service.UserConsentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserConsentServiceImpl implements UserConsentService {

    private final UserRepository userRepository;
    private final UserConsentRepository userConsentRepository;
    private final UserConsentRecordRepository consentRecordRepository;
    private final ConsentAuditLogRepository consentAuditLogRepository;
    private final ConsentMapper consentMapper;
    private final UserAuditService auditService;

    public UserConsentServiceImpl(
            UserRepository userRepository,
            UserConsentRepository userConsentRepository,
            UserConsentRecordRepository consentRecordRepository,
            ConsentAuditLogRepository consentAuditLogRepository,
            ConsentMapper consentMapper,
            UserAuditService auditService
    ) {
        this.userRepository = userRepository;
        this.userConsentRepository = userConsentRepository;
        this.consentRecordRepository = consentRecordRepository;
        this.consentAuditLogRepository = consentAuditLogRepository;
        this.consentMapper = consentMapper;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public ConsentResponse recordConsent(Long userId, ConsentRecordRequest request, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        String version = request.consentVersion().trim();
        LocalDateTime now = LocalDateTime.now();

        Optional<UserConsent> existingOpt = userConsentRepository.findByUser_UserIdAndConsentTypeAndConsentVersion(
                userId,
                request.consentType(),
                version
        );

        ConsentStatus previousStatus = existingOpt
                .map(c -> c.isAccepted() ? ConsentStatus.GRANTED : ConsentStatus.WITHDRAWN)
                .orElse(null);

        UserConsent consent = existingOpt.orElseGet(UserConsent::new);
        consent.setUser(user);
        consent.setConsentType(request.consentType());
        consent.setConsentVersion(version);
        consent.setAccepted(request.accepted());
        if (consent.getConsentedAt() == null || request.accepted()) {
            consent.setConsentedAt(now);
        }
        consent.setWithdrawnAt(request.accepted() ? null : now);
        consent.setIpAddress(truncate(ipAddress, 45));

        UserConsent savedConsent = userConsentRepository.save(consent);

        ConsentStatus newStatus = request.accepted() ? ConsentStatus.GRANTED : ConsentStatus.WITHDRAWN;
        ConsentSource source = request.consentSource() != null ? request.consentSource() : ConsentSource.API;

        UserConsentRecord historyRecord = new UserConsentRecord();
        historyRecord.setConsentReference("CNS-" + UUID.randomUUID());
        historyRecord.setUser(user);
        historyRecord.setConsentType(request.consentType());
        historyRecord.setConsentStatus(newStatus);
        historyRecord.setConsentSource(source);
        historyRecord.setPolicyVersion(version);
        historyRecord.setConsentDescription(request.consentDescription());
        historyRecord.setConsentedAt(now);
        if (!request.accepted()) {
            historyRecord.setWithdrawnAt(now);
        }
        historyRecord.setIpAddressHash(hashIpAddress(ipAddress));
        historyRecord.setRecordedBy(user);
        UserConsentRecord savedRecord = consentRecordRepository.save(historyRecord);

        ConsentAuditLog auditLog = new ConsentAuditLog();
        auditLog.setConsentRecord(savedRecord);
        auditLog.setUser(user);
        auditLog.setActionType(existingOpt.isPresent()
                ? ConsentActionType.CONSENT_UPDATED
                : (request.accepted() ? ConsentActionType.CONSENT_GRANTED : ConsentActionType.CONSENT_RECORDED));
        auditLog.setPreviousStatus(previousStatus);
        auditLog.setNewStatus(newStatus);
        auditLog.setChangeReason(request.consentDescription());
        auditLog.setChangedBy(user);
        auditLog.setChangeSource(source.name());
        consentAuditLogRepository.save(auditLog);

        auditService.recordConsentActivity(
                user,
                UserConstants.ACTIVITY_CONSENT_RECORDED,
                request.consentType(),
                version
        );

        return consentMapper.toResponse(savedConsent);
    }

    @Override
    @Transactional
    public ConsentResponse withdrawConsent(Long userId, ConsentWithdrawRequest request, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        String version = request.consentVersion().trim();
        UserConsent consent = userConsentRepository.findByUser_UserIdAndConsentTypeAndConsentVersion(
                        userId,
                        request.consentType(),
                        version
                )
                .orElseThrow(() -> new InvalidUserOperationException(
                        "No consent record found for " + request.consentType() + " version " + version
                ));

        if (!consent.isAccepted()) {
            throw new InvalidUserOperationException("Consent has already been withdrawn for this version");
        }

        LocalDateTime now = LocalDateTime.now();
        if (consent.getConsentedAt() != null && now.isBefore(consent.getConsentedAt())) {
            now = consent.getConsentedAt();
        }
        consent.setAccepted(false);
        consent.setWithdrawnAt(now);
        consent.setIpAddress(truncate(ipAddress, 45));
        UserConsent savedConsent = userConsentRepository.save(consent);

        ConsentSource source = request.consentSource() != null ? request.consentSource() : ConsentSource.API;

        UserConsentRecord historyRecord = new UserConsentRecord();
        historyRecord.setConsentReference("CNS-" + UUID.randomUUID());
        historyRecord.setUser(user);
        historyRecord.setConsentType(request.consentType());
        historyRecord.setConsentStatus(ConsentStatus.WITHDRAWN);
        historyRecord.setConsentSource(source);
        historyRecord.setPolicyVersion(version);
        historyRecord.setConsentDescription(request.reason());
        historyRecord.setConsentedAt(consent.getConsentedAt());
        historyRecord.setWithdrawnAt(now);
        historyRecord.setIpAddressHash(hashIpAddress(ipAddress));
        historyRecord.setRecordedBy(user);
        UserConsentRecord savedRecord = consentRecordRepository.save(historyRecord);

        ConsentAuditLog auditLog = new ConsentAuditLog();
        auditLog.setConsentRecord(savedRecord);
        auditLog.setUser(user);
        auditLog.setActionType(ConsentActionType.CONSENT_WITHDRAWN);
        auditLog.setPreviousStatus(ConsentStatus.GRANTED);
        auditLog.setNewStatus(ConsentStatus.WITHDRAWN);
        auditLog.setChangeReason(request.reason());
        auditLog.setChangedBy(user);
        auditLog.setChangeSource(source.name());
        consentAuditLogRepository.save(auditLog);

        auditService.recordConsentActivity(
                user,
                UserConstants.ACTIVITY_CONSENT_WITHDRAWN,
                request.consentType(),
                version
        );

        return consentMapper.toResponse(savedConsent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponse> getCustomerConsents(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        return userConsentRepository.findByUser_UserIdOrderByConsentedAtDesc(userId).stream()
                .map(consentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentHistoryResponse> getCustomerConsentHistory(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with id: " + userId);
        }
        return consentRecordRepository.findByUser_UserIdOrderByCreatedAtDesc(userId).stream()
                .map(consentMapper::toHistoryResponse)
                .toList();
    }

    private String hashIpAddress(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ipAddress.trim().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            return null;
        }
    }

    private String truncate(String value, int maxLen) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }
}
