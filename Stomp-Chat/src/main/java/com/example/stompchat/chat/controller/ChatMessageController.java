package com.example.stompchat.chat.controller;

import com.example.stompchat.chat.domain.ChatRoom;
import com.example.stompchat.chat.dto.ChatMessageRequest;
import com.example.stompchat.chat.dto.ChatMessageResponse;
import com.example.stompchat.chat.dto.ChatMessageType;
import com.example.stompchat.chat.dto.ChatNotificationResponse;
import com.example.stompchat.chat.service.ChatRoomService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatRoomService chatRoomService;

    @MessageMapping("/chat/enter")
    public void enter(ChatMessageRequest request) {
        chatRoomService.join(request.roomId(), request.sender());

        ChatRoom chatRoom = chatRoomService.getRoom(request.roomId());
        ChatMessageResponse response = new ChatMessageResponse(
                request.roomId(),
                request.sender(),
                request.sender() + "님이 입장했습니다.",
                ChatMessageType.ENTER,
                LocalDateTime.now(),
                chatRoom.getParticipants()
        );

        messagingTemplate.convertAndSend(roomDestination(request.roomId()), response);
    }

    @MessageMapping("/chat/message")
    public void message(ChatMessageRequest request) {
        chatRoomService.validateParticipant(request.roomId(), request.sender());

        ChatRoom chatRoom = chatRoomService.getRoom(request.roomId());
        ChatMessageResponse response = new ChatMessageResponse(
                request.roomId(),
                request.sender(),
                request.message(),
                ChatMessageType.TALK,
                LocalDateTime.now(),
                chatRoom.getParticipants()
        );

        // 1. 현재 채팅방을 열고 있는 사용자에게 전달
        messagingTemplate.convertAndSend(roomDestination(request.roomId()), response);

        // 2. 현재 채팅방을 열지 않은 사용자도 목록/토스트를 갱신할 수 있도록 사용자별 알림 큐로 전달
        sendNotificationToParticipants(chatRoom, response);
    }

    @MessageMapping("/chat/leave")
    public void leave(ChatMessageRequest request) {
        chatRoomService.leave(request.roomId(), request.sender());

        ChatRoom chatRoom = chatRoomService.getRoom(request.roomId());
        ChatMessageResponse response = new ChatMessageResponse(
                request.roomId(),
                request.sender(),
                request.sender() + "님이 퇴장했습니다.",
                ChatMessageType.LEAVE,
                LocalDateTime.now(),
                chatRoom.getParticipants()
        );

        messagingTemplate.convertAndSend(roomDestination(request.roomId()), response);
    }

    private void sendNotificationToParticipants(ChatRoom chatRoom, ChatMessageResponse response) {
        ChatNotificationResponse notification = new ChatNotificationResponse(
                response.roomId(),
                chatRoom.getName(),
                response.sender(),
                response.message(),
                response.type(),
                response.sentAt(),
                response.participants()
        );

        chatRoom.getParticipants()
                .stream()
                .filter(participant -> !participant.equals(response.sender()))
                .forEach(participant ->
                        messagingTemplate.convertAndSendToUser(
                                participant,
                                "/queue/chat-notification",
                                notification
                        )
                );
    }

    private String roomDestination(Long roomId) {
        return "/sub/chat/room/" + roomId;
    }
}
