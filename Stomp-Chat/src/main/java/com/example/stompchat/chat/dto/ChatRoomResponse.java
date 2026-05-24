package com.example.stompchat.chat.dto;

import java.util.Set;

public record ChatRoomResponse(
        Long roomId,
        String name,
        Set<String> participants
) {
}
