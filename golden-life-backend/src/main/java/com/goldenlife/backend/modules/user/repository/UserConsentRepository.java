package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.UserConsent;
import com.goldenlife.backend.modules.user.enums.ConsentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserConsentRepository extends JpaRepository<UserConsent, Long> {

    List<UserConsent> findByUser_UserIdOrderByConsentedAtDesc(Long userId);

    Optional<UserConsent> findByUser_UserIdAndConsentTypeAndConsentVersion(
            Long userId,
            ConsentType consentType,
            String consentVersion
    );
}
