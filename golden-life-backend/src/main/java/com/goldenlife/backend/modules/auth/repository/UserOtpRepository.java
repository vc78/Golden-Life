package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.UserOtp;
import com.goldenlife.backend.modules.auth.enums.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserOtpRepository extends JpaRepository<UserOtp, Long> {

    Optional<UserOtp> findTopByMobileNumberAndPurposeOrderByCreatedAtDesc(String mobileNumber, OtpPurpose purpose);

    Optional<UserOtp> findTopByMobileNumberAndPurposeAndUsedFalseOrderByCreatedAtDesc(String mobileNumber, OtpPurpose purpose);

    long countByMobileNumberAndCreatedAtAfter(String mobileNumber, LocalDateTime since);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserOtp o SET o.used = true WHERE o.mobileNumber = :mobileNumber AND o.purpose = :purpose AND o.used = false")
    int invalidateActiveOtps(@Param("mobileNumber") String mobileNumber, @Param("purpose") OtpPurpose purpose);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserOtp o SET o.used = true, o.verifiedAt = :now WHERE o.otpId = :otpId AND o.used = false AND o.expiresAt > :now")
    int consumeOtpAtomically(@Param("otpId") Long otpId, @Param("now") LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserOtp o SET o.attempts = o.attempts + 1 WHERE o.otpId = :otpId AND o.used = false")
    int incrementAttempts(@Param("otpId") Long otpId);
}
