package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.MessageType;
import com.goldenlife.backend.modules.support.enums.SenderType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_messages")
public class SupportMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_message_id")
    private Long supportMessageId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_user_id")
    private User sender;
    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    private SenderType senderType;
    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private MessageType messageType = MessageType.TEXT;
    @Column(name = "message_content", nullable = false, columnDefinition = "text")
    private String content;
    @Column(name = "is_internal", nullable = false)
    private boolean internal;
    @Column(name = "is_read", nullable = false)
    private boolean read;
    @Column(name = "read_at")
    private LocalDateTime readAt;
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getSupportMessageId() {
        return supportMessageId;
    }

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User v) {
        sender = v;
    }

    public SenderType getSenderType() {
        return senderType;
    }

    public void setSenderType(SenderType v) {
        senderType = v;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType v) {
        messageType = v;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String v) {
        content = v;
    }

    public boolean isInternal() {
        return internal;
    }

    public void setInternal(boolean v) {
        internal = v;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
