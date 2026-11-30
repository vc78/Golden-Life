package com.goldenlife.backend.modules.support.dto.response;

import com.goldenlife.backend.modules.support.enums.InternalNoteType;
import java.time.LocalDateTime;

public record SupportInternalNoteResponse(Long noteId, InternalNoteType noteType, String content, boolean important,
        Long createdById, LocalDateTime createdAt) {
}
