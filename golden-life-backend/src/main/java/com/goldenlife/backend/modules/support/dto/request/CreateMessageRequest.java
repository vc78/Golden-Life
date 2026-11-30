package com.goldenlife.backend.modules.support.dto.request;

import jakarta.validation.constraints.*;

public record CreateMessageRequest(@NotBlank @Size(max = 10000) String content) {
}
