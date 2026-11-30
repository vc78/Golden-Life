package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.SecurityAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityAuditLogRepository extends JpaRepository<SecurityAuditLog, Long> {
}
