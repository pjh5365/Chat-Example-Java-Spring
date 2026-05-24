package com.example.stompchat.chat.service;

import com.example.stompchat.chat.domain.ChatRoom;
import com.example.stompchat.chat.dto.ChatRoomCreateRequest;
import com.example.stompchat.chat.dto.ChatRoomResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ChatRoomService {

    private final AtomicLong roomIdGenerator = new AtomicLong(0);
    private final ConcurrentHashMap<Long, ChatRoom> chatRooms = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        createRoom(new ChatRoomCreateRequest("1:1 채팅방", Set.of("user1", "user2")));
        createRoom(new ChatRoomCreateRequest("그룹 채팅방", Set.of("user1", "user2", "user3")));
    }

    public ChatRoomResponse createRoom(ChatRoomCreateRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new RuntimeException("채팅방 이름은 필수입니다.");
        }

        Long roomId = roomIdGenerator.incrementAndGet();
        ChatRoom chatRoom = new ChatRoom(roomId, request.name(), request.participants());
        chatRooms.put(roomId, chatRoom);

        return toResponse(chatRoom);
    }

    public List<ChatRoomResponse> findAllRooms() {
        return chatRooms.values()
                .stream()
                .sorted(Comparator.comparing(ChatRoom::getRoomId))
                .map(this::toResponse)
                .toList();
    }

    public ChatRoomResponse findRoom(Long roomId) {
        return toResponse(getRoom(roomId));
    }

    public ChatRoom getRoom(Long roomId) {
        if (roomId == null) {
            throw new RuntimeException("채팅방 ID는 필수입니다.");
        }

        ChatRoom chatRoom = chatRooms.get(roomId);

        if (chatRoom == null) {
            throw new RuntimeException("존재하지 않는 채팅방입니다. roomId=" + roomId);
        }

        return chatRoom;
    }

    public void join(Long roomId, String username) {
        ChatRoom chatRoom = getRoom(roomId);
        chatRoom.join(username);
    }

    public void leave(Long roomId, String username) {
        ChatRoom chatRoom = getRoom(roomId);
        chatRoom.leave(username);
    }

    public void validateParticipant(Long roomId, String username) {
        ChatRoom chatRoom = getRoom(roomId);

        if (!chatRoom.contains(username)) {
            throw new RuntimeException("채팅방 참여자만 메시지를 보낼 수 있습니다. roomId=" + roomId + ", sender=" + username);
        }
    }

    private ChatRoomResponse toResponse(ChatRoom chatRoom) {
        return new ChatRoomResponse(
                chatRoom.getRoomId(),
                chatRoom.getName(),
                chatRoom.getParticipants()
        );
    }
}
