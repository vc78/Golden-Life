package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.KpiDefinition;
import com.goldenlife.backend.modules.analytics.enums.KpiCategory;
import com.goldenlife.backend.modules.analytics.enums.KpiStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KpiDefinitionRepository extends JpaRepository<KpiDefinition, Long> {

    Optional<KpiDefinition> findByKpiCodeIgnoreCase(String kpiCode);

    List<KpiDefinition> findByKpiStatusOrderByKpiCategoryAscKpiCodeAsc(KpiStatus status);

    List<KpiDefinition> findByKpiCategoryAndKpiStatusOrderByKpiCodeAsc(KpiCategory category, KpiStatus status);
}
