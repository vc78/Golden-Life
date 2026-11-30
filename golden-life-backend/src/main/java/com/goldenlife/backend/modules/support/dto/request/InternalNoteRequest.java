package com.goldenlife.backend.modules.support.dto.request;

import com.goldenlife.backend.modules.support.enums.InternalNoteType;
import jakarta.validation.constraints.*;

public record InternalNoteRequest(@NotNull InternalNoteType noteType, @NotBlank @Size(max = 10000) String content,
        boolean important) {
}
