package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.UserSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findBySessionIdAndUser_UserId(Long sessionId, Long userId);

    Page<UserSession> findByUser_UserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(
            Long userId,
            LocalDateTime now,
            Pageable pageable
    );

    boolean existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(Long sessionId, LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE UserSession s
            SET s.sessionTokenHash = :newHash,
                s.lastActivityAt = :now,
                s.expiresAt = :newExpiresAt
            WHERE s.sessionId = :sessionId
              AND s.sessionTokenHash = :expectedOldHash
              AND s.revokedAt IS NULL
              AND s.expiresAt > :now
            """)
    int rotateRefreshTokenAtomically(
            @Param("sessionId") Long sessionId,
            @Param("expectedOldHash") String expectedOldHash,
            @Param("newHash") String newHash,
            @Param("now") LocalDateTime now,
            @Param("newExpiresAt") LocalDateTime newExpiresAt
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserSession s SET s.revokedAt = :now WHERE s.sessionId = :sessionId AND s.user.userId = :userId AND s.revokedAt IS NULL")
    int revokeSessionByIdAndUserId(
            @Param("sessionId") Long sessionId,
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE UserSession s SET s.revokedAt = :now WHERE s.user.userId = :userId AND s.revokedAt IS NULL")
    int revokeAllActiveSessionsForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
