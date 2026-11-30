package com.goldenlife.backend.modules.order.entity;

import com.goldenlife.backend.modules.order.enums.OrderNoteType;
import com.goldenlife.backend.modules.order.enums.OrderNoteVisibility;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_notes")
public class OrderNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "note_id")
    private Long noteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "note_type", nullable = false)
    private OrderNoteType noteType = OrderNoteType.INTERNAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false)
    private OrderNoteVisibility visibility = OrderNoteVisibility.INTERNAL;

    @Column(name = "note_content", nullable = false, columnDefinition = "text")
    private String noteContent;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public OrderNote() {
    }

    public Long getNoteId() {
        return noteId;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public void setOrder(OrderEntity order) {
        this.order = order;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public OrderNoteType getNoteType() {
        return noteType;
    }

    public void setNoteType(OrderNoteType noteType) {
        this.noteType = noteType;
    }

    public OrderNoteVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(OrderNoteVisibility visibility) {
        this.visibility = visibility;
    }

    public String getNoteContent() {
        return noteContent;
    }

    public void setNoteContent(String noteContent) {
        this.noteContent = noteContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
