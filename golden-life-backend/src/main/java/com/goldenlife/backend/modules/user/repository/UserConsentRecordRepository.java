package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.UserConsentRecord;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserConsentRecordRepository extends JpaRepository<UserConsentRecord, Long> {

    List<UserConsentRecord> findByUser_UserIdOrderByCreatedAtDesc(Long userId);

    Optional<UserConsentRecord> findByConsentReferenceAndUser_UserId(String consentReference, Long userId);

    Optional<UserConsentRecord> findFirstByUser_UserIdAndConsentTypeAndPolicyVersionOrderByCreatedAtDesc(
            Long userId,
            ConsentType consentType,
            String policyVersion
    );
}
