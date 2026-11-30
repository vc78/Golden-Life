package com.goldenlife.backend.modules.support.dto.response;

import com.goldenlife.backend.modules.support.enums.*;
import java.time.LocalDateTime;

public record SupportMessageResponse(Long messageId, SenderType senderType, String senderName, MessageType messageType,
        String content, boolean internal, boolean read, LocalDateTime createdAt) {
}
