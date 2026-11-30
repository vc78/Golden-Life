package com.goldenlife.backend.modules.compliance.repository;

import com.goldenlife.backend.modules.compliance.entity.ComplianceAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplianceAuditLogRepository extends JpaRepository<ComplianceAuditLog, Long> {
}
