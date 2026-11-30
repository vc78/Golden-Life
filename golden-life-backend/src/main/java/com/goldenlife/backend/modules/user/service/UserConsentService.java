package com.goldenlife.backend.modules.user.service;

import com.goldenlife.backend.modules.user.dto.request.ConsentRecordRequest;
import com.goldenlife.backend.modules.user.dto.request.ConsentWithdrawRequest;
import com.goldenlife.backend.modules.user.dto.response.ConsentHistoryResponse;
import com.goldenlife.backend.modules.user.dto.response.ConsentResponse;

import java.util.List;

/**
 * Service contract for recording, withdrawing, and auditing customer consents.
 */
public interface UserConsentService {

    ConsentResponse recordConsent(Long userId, ConsentRecordRequest request, String ipAddress);

    ConsentResponse withdrawConsent(Long userId, ConsentWithdrawRequest request, String ipAddress);

    List<ConsentResponse> getCustomerConsents(Long userId);

    List<ConsentHistoryResponse> getCustomerConsentHistory(Long userId);
}
