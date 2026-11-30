package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.DashboardStatus;
import com.goldenlife.backend.modules.analytics.enums.DashboardType;
import com.goldenlife.backend.modules.analytics.enums.DashboardVisibility;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dashboard_definitions")
public class DashboardDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dashboard_id")
    private Long dashboardId;

    @Column(name = "dashboard_code", nullable = false, length = 100, unique = true)
    private String dashboardCode;

    @Column(name = "dashboard_name", nullable = false, length = 200)
    private String dashboardName;

    @Column(name = "dashboard_description", length = 1000)
    private String dashboardDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "dashboard_type", nullable = false)
    private DashboardType dashboardType = DashboardType.CUSTOM;

    @Column(name = "dashboard_configuration", columnDefinition = "json")
    private String dashboardConfiguration;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    private DashboardVisibility visibility = DashboardVisibility.ROLE_BASED;

    @Column(name = "is_default", nullable = false)
    private boolean defaultDashboard = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "dashboard_status", nullable = false)
    private DashboardStatus dashboardStatus = DashboardStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getDashboardId() {
        return dashboardId;
    }

    public String getDashboardCode() {
        return dashboardCode;
    }

    public void setDashboardCode(String dashboardCode) {
        this.dashboardCode = dashboardCode;
    }

    public String getDashboardName() {
        return dashboardName;
    }

    public void setDashboardName(String dashboardName) {
        this.dashboardName = dashboardName;
    }

    public String getDashboardDescription() {
        return dashboardDescription;
    }

    public void setDashboardDescription(String dashboardDescription) {
        this.dashboardDescription = dashboardDescription;
    }

    public DashboardType getDashboardType() {
        return dashboardType;
    }

    public void setDashboardType(DashboardType dashboardType) {
        this.dashboardType = dashboardType;
    }

    public String getDashboardConfiguration() {
        return dashboardConfiguration;
    }

    public void setDashboardConfiguration(String dashboardConfiguration) {
        this.dashboardConfiguration = dashboardConfiguration;
    }

    public DashboardVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(DashboardVisibility visibility) {
        this.visibility = visibility;
    }

    public boolean isDefaultDashboard() {
        return defaultDashboard;
    }

    public void setDefaultDashboard(boolean defaultDashboard) {
        this.defaultDashboard = defaultDashboard;
    }

    public DashboardStatus getDashboardStatus() {
        return dashboardStatus;
    }

    public void setDashboardStatus(DashboardStatus dashboardStatus) {
        this.dashboardStatus = dashboardStatus;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
