package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.ReportExecutionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportExecutionLogRepository extends JpaRepository<ReportExecutionLog, Long> {

    @Query(
            value = """
                    SELECT l FROM ReportExecutionLog l
                    JOIN FETCH l.reportDefinition r
                    LEFT JOIN FETCH l.executedBy u
                    WHERE (:reportId IS NULL OR r.reportId = :reportId)
                    """,
            countQuery = """
                    SELECT COUNT(l) FROM ReportExecutionLog l
                    JOIN l.reportDefinition r
                    WHERE (:reportId IS NULL OR r.reportId = :reportId)
                    """
    )
    Page<ReportExecutionLog> searchExecutionLogs(@Param("reportId") Long reportId, Pageable pageable);
}
