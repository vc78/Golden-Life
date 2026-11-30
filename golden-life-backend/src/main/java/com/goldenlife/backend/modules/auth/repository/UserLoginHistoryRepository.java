package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.UserLoginHistory;
import com.goldenlife.backend.modules.auth.enums.LoginStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserLoginHistoryRepository extends JpaRepository<UserLoginHistory, Long> {

    Optional<UserLoginHistory> findTopByUser_UserIdAndLoginStatusOrderByLoginAtDesc(Long userId, LoginStatus status);

    Optional<UserLoginHistory> findTopByLoginIdentifierHashAndLoginStatusOrderByLoginAtDesc(
            String loginIdentifierHash,
            LoginStatus status
    );

    long countByUser_UserIdAndLoginStatusAndLoginAtAfter(Long userId, LoginStatus status, LocalDateTime after);

    long countByLoginIdentifierHashAndLoginStatusAndLoginAtAfter(
            String loginIdentifierHash,
            LoginStatus status,
            LocalDateTime after
    );
}
