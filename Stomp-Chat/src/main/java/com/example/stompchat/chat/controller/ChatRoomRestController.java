package com.example.stompchat.chat.controller;

import com.example.stompchat.chat.dto.ChatRoomCreateRequest;
import com.example.stompchat.chat.dto.ChatRoomResponse;
import com.example.stompchat.chat.service.ChatRoomService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat/rooms")
public class ChatRoomRestController {

    private final ChatRoomService chatRoomService;

    public ChatRoomRestController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }

    @PostMapping
    public ChatRoomResponse createRoom(@RequestBody ChatRoomCreateRequest request) {
        return chatRoomService.createRoom(request);
    }

    @GetMapping
    public List<ChatRoomResponse> findAllRooms() {
        return chatRoomService.findAllRooms();
    }

    @GetMapping("/{roomId}")
    public ChatRoomResponse findRoom(@PathVariable Long roomId) {
        return chatRoomService.findRoom(roomId);
    }
}
