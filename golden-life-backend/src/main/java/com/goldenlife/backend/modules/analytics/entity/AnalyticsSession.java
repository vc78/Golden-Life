package com.goldenlife.backend.modules.analytics.entity;

import com.goldenlife.backend.modules.analytics.enums.AnalyticsSessionSource;
import com.goldenlife.backend.modules.analytics.enums.AnalyticsSessionStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "analytics_sessions")
public class AnalyticsSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "analytics_session_id")
    private Long analyticsSessionId;

    @Column(name = "session_identifier", nullable = false, length = 150, unique = true)
    private String sessionIdentifier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_source", nullable = false)
    private AnalyticsSessionSource sessionSource;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "browser_name", length = 100)
    private String browserName;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Column(name = "landing_page", length = 1000)
    private String landingPage;

    @Column(name = "exit_page", length = 1000)
    private String exitPage;

    @Column(name = "session_started_at", nullable = false)
    private LocalDateTime sessionStartedAt;

    @Column(name = "session_ended_at")
    private LocalDateTime sessionEndedAt;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds = 0;

    @Column(name = "page_view_count", nullable = false)
    private int pageViewCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false)
    private AnalyticsSessionStatus sessionStatus = AnalyticsSessionStatus.ACTIVE;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getAnalyticsSessionId() {
        return analyticsSessionId;
    }

    public String getSessionIdentifier() {
        return sessionIdentifier;
    }

    public void setSessionIdentifier(String sessionIdentifier) {
        this.sessionIdentifier = sessionIdentifier;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AnalyticsSessionSource getSessionSource() {
        return sessionSource;
    }

    public void setSessionSource(AnalyticsSessionSource sessionSource) {
        this.sessionSource = sessionSource;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrowserName() {
        return browserName;
    }

    public void setBrowserName(String browserName) {
        this.browserName = browserName;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getLandingPage() {
        return landingPage;
    }

    public void setLandingPage(String landingPage) {
        this.landingPage = landingPage;
    }

    public String getExitPage() {
        return exitPage;
    }

    public void setExitPage(String exitPage) {
        this.exitPage = exitPage;
    }

    public LocalDateTime getSessionStartedAt() {
        return sessionStartedAt;
    }

    public void setSessionStartedAt(LocalDateTime sessionStartedAt) {
        this.sessionStartedAt = sessionStartedAt;
    }

    public LocalDateTime getSessionEndedAt() {
        return sessionEndedAt;
    }

    public void setSessionEndedAt(LocalDateTime sessionEndedAt) {
        this.sessionEndedAt = sessionEndedAt;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public int getPageViewCount() {
        return pageViewCount;
    }

    public void setPageViewCount(int pageViewCount) {
        this.pageViewCount = pageViewCount;
    }

    public AnalyticsSessionStatus getSessionStatus() {
        return sessionStatus;
    }

    public void setSessionStatus(AnalyticsSessionStatus sessionStatus) {
        this.sessionStatus = sessionStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
