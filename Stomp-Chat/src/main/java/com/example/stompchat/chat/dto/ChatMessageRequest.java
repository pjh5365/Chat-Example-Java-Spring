package com.example.stompchat.chat.dto;

public record ChatMessageRequest(
        Long roomId,
        String sender,
        String message
) {
}
