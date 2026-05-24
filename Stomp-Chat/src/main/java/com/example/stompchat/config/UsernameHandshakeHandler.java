package com.example.stompchat.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

import static com.example.stompchat.config.UsernameHandshakeInterceptor.USERNAME_ATTRIBUTE;

public class UsernameHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(
            ServerHttpRequest request,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes
    ) {
        String username = (String) attributes.get(USERNAME_ATTRIBUTE);
        return new StompPrincipal(username);
    }
}
