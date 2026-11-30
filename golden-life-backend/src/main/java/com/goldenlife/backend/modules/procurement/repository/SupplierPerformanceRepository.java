package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SupplierPerformanceRepository extends JpaRepository<SupplierPerformance, Long> {

    boolean existsBySupplier_SupplierIdAndEvaluationPeriodStartAndEvaluationPeriodEnd(
            Long supplierId,
            LocalDate periodStart,
            LocalDate periodEnd
    );

    @Query("""
            SELECT p FROM SupplierPerformance p
            JOIN FETCH p.supplier s
            LEFT JOIN FETCH p.evaluatedBy u
            WHERE s.supplierId = :supplierId
            ORDER BY p.evaluationPeriodEnd DESC, p.performanceId DESC
            """)
    List<SupplierPerformance> findBySupplierIdWithDetails(@Param("supplierId") Long supplierId);
}
