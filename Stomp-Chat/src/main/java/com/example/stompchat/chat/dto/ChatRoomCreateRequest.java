package com.example.stompchat.chat.dto;

import java.util.Set;

public record ChatRoomCreateRequest(
        String name,
        Set<String> participants
) {
}
