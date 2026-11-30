package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.InternalNoteType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_internal_notes")
public class SupportInternalNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_internal_note_id")
    private Long supportInternalNoteId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    @Enumerated(EnumType.STRING)
    @Column(name = "note_type", nullable = false)
    private InternalNoteType noteType = InternalNoteType.GENERAL;
    @Column(name = "note_content", nullable = false, columnDefinition = "text")
    private String noteContent;
    @Column(name = "is_important", nullable = false)
    private boolean important;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getSupportInternalNoteId() {
        return supportInternalNoteId;
    }

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User v) {
        createdBy = v;
    }

    public InternalNoteType getNoteType() {
        return noteType;
    }

    public void setNoteType(InternalNoteType v) {
        noteType = v;
    }

    public String getNoteContent() {
        return noteContent;
    }

    public void setNoteContent(String v) {
        noteContent = v;
    }

    public boolean isImportant() {
        return important;
    }

    public void setImportant(boolean v) {
        important = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
