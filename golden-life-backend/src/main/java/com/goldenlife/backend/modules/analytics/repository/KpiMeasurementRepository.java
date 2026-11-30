package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.KpiMeasurement;
import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface KpiMeasurementRepository extends JpaRepository<KpiMeasurement, Long> {

    Optional<KpiMeasurement> findByKpiDefinition_KpiIdAndMeasurementPeriodAndPeriodStartDateAndPeriodEndDate(
            Long kpiId,
            AggregationPeriod period,
            LocalDate periodStartDate,
            LocalDate periodEndDate
    );

    @Query(
            value = """
                    SELECT m FROM KpiMeasurement m
                    JOIN FETCH m.kpiDefinition d
                    WHERE (:kpiCode IS NULL OR LOWER(d.kpiCode) = LOWER(:kpiCode))
                      AND (:period IS NULL OR m.measurementPeriod = :period)
                    """,
            countQuery = """
                    SELECT COUNT(m) FROM KpiMeasurement m
                    JOIN m.kpiDefinition d
                    WHERE (:kpiCode IS NULL OR LOWER(d.kpiCode) = LOWER(:kpiCode))
                      AND (:period IS NULL OR m.measurementPeriod = :period)
                    """
    )
    Page<KpiMeasurement> searchMeasurements(
            @Param("kpiCode") String kpiCode,
            @Param("period") AggregationPeriod period,
            Pageable pageable
    );
}
