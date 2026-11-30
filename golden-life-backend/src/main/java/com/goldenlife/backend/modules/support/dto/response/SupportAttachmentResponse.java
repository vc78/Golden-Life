package com.goldenlife.backend.modules.support.dto.response;

import com.goldenlife.backend.modules.support.enums.AttachmentType;
import java.time.LocalDateTime;

public record SupportAttachmentResponse(Long attachmentId, AttachmentType attachmentType, String originalFileName,
        String storageObjectKey, String mimeType, long fileSizeBytes, String description, LocalDateTime uploadedAt) {
}
