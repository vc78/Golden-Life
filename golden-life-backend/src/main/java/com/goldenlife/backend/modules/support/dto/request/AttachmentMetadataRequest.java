package com.goldenlife.backend.modules.support.dto.request;

import com.goldenlife.backend.modules.support.enums.AttachmentType;
import jakarta.validation.constraints.*;

public record AttachmentMetadataRequest(@NotNull AttachmentType attachmentType,
        @NotBlank @Size(max = 255) String originalFileName, @NotBlank @Size(max = 1000) String storageObjectKey,
        @NotBlank @Size(max = 150) String mimeType, @NotNull @Positive Long fileSizeBytes,
        @Size(max = 500) String description, Long messageId) {
}
