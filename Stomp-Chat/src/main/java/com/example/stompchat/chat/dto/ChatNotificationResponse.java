package com.example.stompchat.chat.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record ChatNotificationResponse(
        Long roomId,
        String roomName,
        String sender,
        String message,
        ChatMessageType type,
        LocalDateTime sentAt,
        Set<String> participants
) {
}
