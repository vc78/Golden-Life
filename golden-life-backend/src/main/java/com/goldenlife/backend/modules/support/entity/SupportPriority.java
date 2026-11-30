package com.goldenlife.backend.modules.support.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_priorities")
public class SupportPriority {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_priority_id")
    private Long supportPriorityId;
    @Column(name = "priority_name", nullable = false, length = 50)
    private String priorityName;
    @Column(name = "priority_code", nullable = false, length = 30)
    private String priorityCode;
    @Column(name = "priority_description", length = 500)
    private String priorityDescription;
    @Column(name = "priority_level", nullable = false)
    private Byte priorityLevel;
    @Column(name = "first_response_time_minutes", nullable = false)
    private Integer firstResponseTimeMinutes;
    @Column(name = "resolution_time_minutes", nullable = false)
    private Integer resolutionTimeMinutes;
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getSupportPriorityId() {
        return supportPriorityId;
    }

    public String getPriorityCode() {
        return priorityCode;
    }

    public Integer getFirstResponseTimeMinutes() {
        return firstResponseTimeMinutes;
    }

    public Integer getResolutionTimeMinutes() {
        return resolutionTimeMinutes;
    }

    public boolean isActive() {
        return active;
    }
}
