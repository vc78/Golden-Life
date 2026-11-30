package com.goldenlife.backend.modules.user.mapper;

import com.goldenlife.backend.modules.user.dto.response.ConsentHistoryResponse;
import com.goldenlife.backend.modules.user.dto.response.ConsentResponse;
import com.goldenlife.backend.modules.user.entity.UserConsent;
import com.goldenlife.backend.modules.user.entity.UserConsentRecord;
import org.springframework.stereotype.Component;

@Component
public class ConsentMapper {

    public ConsentResponse toResponse(UserConsent consent) {
        return new ConsentResponse(
                consent.getConsentId(),
                consent.getUser().getUserId(),
                consent.getConsentType(),
                consent.getConsentVersion(),
                consent.isAccepted(),
                consent.getConsentedAt(),
                consent.getWithdrawnAt(),
                consent.getCreatedAt()
        );
    }

    public ConsentHistoryResponse toHistoryResponse(UserConsentRecord record) {
        return new ConsentHistoryResponse(
                record.getConsentRecordId(),
                record.getConsentReference(),
                record.getUser().getUserId(),
                record.getConsentType(),
                record.getConsentStatus(),
                record.getConsentSource(),
                record.getPolicyVersion(),
                record.getConsentDescription(),
                record.getConsentedAt(),
                record.getWithdrawnAt(),
                record.getCreatedAt()
        );
    }
}
