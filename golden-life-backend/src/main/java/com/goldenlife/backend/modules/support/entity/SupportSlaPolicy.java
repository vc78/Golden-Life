package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.TicketPriority;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_sla_policies")
public class SupportSlaPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_sla_policy_id")
    private Long supportSlaPolicyId;
    @Column(name = "policy_name", nullable = false, length = 150)
    private String policyName;
    @Enumerated(EnumType.STRING)
    @Column(name = "priority_code", nullable = false)
    private TicketPriority priorityCode;
    @Column(name = "first_response_time_minutes", nullable = false)
    private Integer firstResponseTimeMinutes;
    @Column(name = "resolution_time_minutes", nullable = false)
    private Integer resolutionTimeMinutes;
    @Column(name = "escalation_after_minutes")
    private Integer escalationAfterMinutes;
    @Column(name = "business_hours_only", nullable = false)
    private boolean businessHoursOnly = true;
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;
    @Column(name = "effective_until")
    private LocalDateTime effectiveUntil;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public TicketPriority getPriorityCode() {
        return priorityCode;
    }

    public Integer getFirstResponseTimeMinutes() {
        return firstResponseTimeMinutes;
    }

    public Integer getResolutionTimeMinutes() {
        return resolutionTimeMinutes;
    }

    public Integer getEscalationAfterMinutes() {
        return escalationAfterMinutes;
    }

    public boolean isBusinessHoursOnly() {
        return businessHoursOnly;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDateTime getEffectiveUntil() {
        return effectiveUntil;
    }
}
