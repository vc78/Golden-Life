package com.goldenlife.backend.modules.support.entity;

import com.goldenlife.backend.modules.support.enums.AttachmentType;
import com.goldenlife.backend.modules.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "support_attachments")
public class SupportAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "support_attachment_id")
    private Long supportAttachmentId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "support_ticket_id", nullable = false)
    private SupportTicket ticket;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_message_id")
    private SupportMessage message;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;
    @Enumerated(EnumType.STRING)
    @Column(name = "attachment_type", nullable = false)
    private AttachmentType attachmentType;
    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;
    @Column(name = "storage_object_key", nullable = false, length = 1000)
    private String storageObjectKey;
    @Column(name = "mime_type", nullable = false, length = 150)
    private String mimeType;
    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;
    @Column(name = "attachment_description", length = 500)
    private String description;
    @Column(name = "uploaded_at", insertable = false, updatable = false)
    private LocalDateTime uploadedAt;

    public SupportTicket getTicket() {
        return ticket;
    }

    public void setTicket(SupportTicket v) {
        ticket = v;
    }

    public SupportMessage getMessage() {
        return message;
    }

    public void setMessage(SupportMessage v) {
        message = v;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(User v) {
        uploadedBy = v;
    }

    public AttachmentType getAttachmentType() {
        return attachmentType;
    }

    public void setAttachmentType(AttachmentType v) {
        attachmentType = v;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String v) {
        originalFileName = v;
    }

    public String getStorageObjectKey() {
        return storageObjectKey;
    }

    public void setStorageObjectKey(String v) {
        storageObjectKey = v;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String v) {
        mimeType = v;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long v) {
        fileSizeBytes = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        description = v;
    }

    public Long getSupportAttachmentId() {
        return supportAttachmentId;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
