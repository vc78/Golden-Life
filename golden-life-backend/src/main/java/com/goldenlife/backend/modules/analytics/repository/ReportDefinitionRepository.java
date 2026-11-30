package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.ReportDefinition;
import com.goldenlife.backend.modules.analytics.enums.ReportDefinitionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReportDefinitionRepository extends JpaRepository<ReportDefinition, Long> {

    Optional<ReportDefinition> findByReportCodeIgnoreCase(String reportCode);

    List<ReportDefinition> findByReportStatusOrderByReportIdAsc(ReportDefinitionStatus status);
}
