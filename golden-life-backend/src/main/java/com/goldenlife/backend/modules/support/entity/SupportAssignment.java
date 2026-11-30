package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.AssignmentStatus;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_assignments")
public class SupportAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_assignment_id")
    private Long supportAssignmentId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_to", nullable = false)
    private User assignedTo;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;
    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_status", nullable = false)
    private AssignmentStatus assignmentStatus = AssignmentStatus.ASSIGNED;
    @Column(name = "assignment_notes", length = 1000)
    private String assignmentNotes;
    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;
    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getSupportAssignmentId() {
        return supportAssignmentId;
    }

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(User v) {
        assignedTo = v;
    }

    public User getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(User v) {
        assignedBy = v;
    }

    public AssignmentStatus getAssignmentStatus() {
        return assignmentStatus;
    }

    public void setAssignmentStatus(AssignmentStatus v) {
        assignmentStatus = v;
    }

    public String getAssignmentNotes() {
        return assignmentNotes;
    }

    public void setAssignmentNotes(String v) {
        assignmentNotes = v;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime v) {
        assignedAt = v;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime v) {
        completedAt = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
