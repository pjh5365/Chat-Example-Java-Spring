# Stomp Cha

카카오톡처럼 현재 열어둔 채팅방이 아니어도 채팅방 목록에 최신 메시지와 안 읽은 수가 보이도록 만든 예제입니다.

핵심은 모든 채팅방 topic을 구독하지 않는 것입니다.

## 구조

### WebSocket 연결

```text
/ws?username={username}
```

WebSocket handshake 시 username을 `Principal`로 등록합니다.

### 현재 열어둔 채팅방

```text
/sub/chat/room/{roomId}
```

사용자가 실제로 열어둔 방 하나만 구독합니다.

### 나머지 채팅방 알림

```text
/user/queue/chat-notification
```

연결 직후 사용자별 알림 queue 하나만 구독합니다.

## 메시지 전송 시 서버 동작

클라이언트가 아래 destination으로 메시지를 보냅니다.

```text
/pub/chat/message
```

서버는 두 곳으로 메시지를 발행합니다.

```text
/sub/chat/room/{roomId}
```

현재 해당 채팅방을 열어둔 사용자에게 실제 채팅 메시지를 전달합니다.

```text
/user/queue/chat-notification
```

채팅방을 열고 있지 않은 참여자의 채팅방 목록 최신 메시지/토스트 갱신용 알림을 전달합니다.

## 실행

```bash
./gradlew bootRun
```

브라우저 접속:

```text
http://localhost:8080
```

## 테스트 방법

1. 브라우저 탭 2개를 연다.
2. 첫 번째 탭은 `user1`, 두 번째 탭은 `user2`로 연결한다.
3. `user1`은 1번 방을 연다.
4. `user2`는 채팅방 목록 화면에 있거나 2번 방을 연다.
5. `user1`이 1번 방에 메시지를 보내면 `user2`는 `/user/queue/chat-notification`으로 알림을 받고 목록 최신 메시지와 토스트가 갱신된다.
6. `user2`가 1번 방을 열면 그때 `/sub/chat/room/1`을 구독한다.

## 주의

학습용 최소 구현입니다.

- DB 저장 없음
- 실제 인증/인가 없음
- WebSocket handshake query parameter 기반 사용자 식별
- 멀티 서버 고려 없음
- 재접속 후 누락 메시지 복구 없음
