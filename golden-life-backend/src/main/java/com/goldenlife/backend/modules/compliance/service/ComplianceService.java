package com.goldenlife.backend.modules.compliance.service;

import com.goldenlife.backend.modules.compliance.dto.ConsentResponse;
import com.goldenlife.backend.modules.compliance.dto.PrivacyRequestResponse;
import com.goldenlife.backend.modules.compliance.dto.RecordConsentRequest;
import com.goldenlife.backend.modules.compliance.dto.SubmitPrivacyRequest;
import com.goldenlife.backend.modules.compliance.enums.DataAccessRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ComplianceService {

    ConsentResponse recordConsent(Long userId, RecordConsentRequest request, String ipAddress);

    List<ConsentResponse> getUserConsents(Long userId);

    PrivacyRequestResponse submitPrivacyRequest(Long userId, SubmitPrivacyRequest request);

    Page<PrivacyRequestResponse> getMyPrivacyRequests(Long userId, Pageable pageable);

    PrivacyRequestResponse reviewPrivacyRequest(Long requestId, DataAccessRequestStatus targetStatus, Long actorUserId, String notes);
}
