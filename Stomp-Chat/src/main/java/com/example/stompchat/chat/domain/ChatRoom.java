package com.example.stompchat.chat.domain;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import lombok.Getter;

public class ChatRoom {

    @Getter
    private final Long roomId;
    @Getter
    private final String name;
    private final Set<String> participants = ConcurrentHashMap.newKeySet();

    public ChatRoom(Long roomId, String name, Set<String> participants) {
        this.roomId = roomId;
        this.name = name;

        if (participants != null) {
            this.participants.addAll(participants);
        }
    }

    public Set<String> getParticipants() {
        return Collections.unmodifiableSet(participants);
    }

    public void join(String username) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("사용자 이름은 필수입니다.");
        }

        participants.add(username);
    }

    public void leave(String username) {
        if (username == null || username.isBlank()) {
            throw new RuntimeException("사용자 이름은 필수입니다.");
        }

        participants.remove(username);
    }

    public boolean contains(String username) {
        return participants.contains(username);
    }
}
