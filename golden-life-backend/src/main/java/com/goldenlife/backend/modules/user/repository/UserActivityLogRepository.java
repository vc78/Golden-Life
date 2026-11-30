package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.UserActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserActivityLogRepository extends JpaRepository<UserActivityLog, Long> {
    Page<UserActivityLog> findByUser_UserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
