package com.example.avatars.socket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class WebSocketSessionRegistry {

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<UUID, Set<WebSocketSession>> sessionsByUser = new ConcurrentHashMap<>();

    public WebSocketSessionRegistry(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(UUID userId, WebSocketSession session) {
        sessionsByUser.computeIfAbsent(userId, __ -> new CopyOnWriteArraySet<>()).add(session);
    }

    public void unregister(UUID userId, WebSocketSession session) {
        Set<WebSocketSession> set = sessionsByUser.get(userId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                sessionsByUser.remove(userId);
            }
        }
    }

    public void notifyAvatarChanged(UUID userId, String avatarUrl) {
        sendToUser(userId, "avatar.changed", Map.of("avatarUrl", avatarUrl));
    }

    public void sendConnected(UUID userId, WebSocketSession session) {
        try {
            String json = objectMapper.writeValueAsString(Map.of(
                    "event", "connected",
                    "data", Map.of("userId", userId.toString())
            ));
            session.sendMessage(new TextMessage(json));
        } catch (IOException ignored) {
        }
    }

    public void disconnectAll(UUID userId) {
        Set<WebSocketSession> set = sessionsByUser.remove(userId);
        if (set == null) return;

        for (WebSocketSession s : set) {
            try {
                s.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void sendToUser(UUID userId, String event, Map<String, Object> data) {
        Set<WebSocketSession> set = sessionsByUser.get(userId);
        if (set == null || set.isEmpty()) return;

        String json;
        try {
            json = objectMapper.writeValueAsString(Map.of("event", event, "data", data));
        } catch (Exception e) {
            return;
        }

        TextMessage msg = new TextMessage(json);

        for (WebSocketSession s : set) {
            try {
                if (s.isOpen()) {
                    s.sendMessage(msg);
                }
            } catch (IOException ignored) {
            }
        }
    }
}
