package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.DashboardDefinition;
import com.goldenlife.backend.modules.analytics.enums.DashboardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DashboardDefinitionRepository extends JpaRepository<DashboardDefinition, Long> {

    Optional<DashboardDefinition> findByDashboardCodeIgnoreCase(String dashboardCode);

    List<DashboardDefinition> findByDashboardStatusOrderByDashboardIdAsc(DashboardStatus status);
}
