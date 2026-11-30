package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.ConsentAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsentAuditLogRepository extends JpaRepository<ConsentAuditLog, Long> {
    List<ConsentAuditLog> findByUser_UserIdOrderByChangedAtDesc(Long userId);
}
