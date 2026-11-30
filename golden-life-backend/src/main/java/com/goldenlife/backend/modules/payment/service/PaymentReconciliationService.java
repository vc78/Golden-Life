package com.goldenlife.backend.modules.payment.service;

import com.goldenlife.backend.modules.payment.dto.request.ReconciliationRequest;
import com.goldenlife.backend.modules.payment.dto.response.PaymentPagedResponse;
import com.goldenlife.backend.modules.payment.dto.response.ReconciliationResponse;
import org.springframework.data.domain.Pageable;

public interface PaymentReconciliationService {

    ReconciliationResponse runReconciliation(Long adminUserId, ReconciliationRequest request);

    PaymentPagedResponse<ReconciliationResponse> listReconciliations(Pageable pageable);

    ReconciliationResponse getReconciliation(Long reconciliationId);
}
