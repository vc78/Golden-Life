package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.entity.DashboardWidget;
import com.goldenlife.backend.modules.analytics.enums.WidgetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DashboardWidgetRepository extends JpaRepository<DashboardWidget, Long> {

    @Query("""
            SELECT w FROM DashboardWidget w
            LEFT JOIN FETCH w.kpiDefinition
            LEFT JOIN FETCH w.reportDefinition
            WHERE w.dashboard.dashboardId = :dashboardId
              AND w.widgetStatus = :status
            ORDER BY w.displayOrder ASC, w.dashboardWidgetId ASC
            """)
    List<DashboardWidget> findActiveWidgetsByDashboardId(
            @Param("dashboardId") Long dashboardId,
            @Param("status") WidgetStatus status
    );
}
