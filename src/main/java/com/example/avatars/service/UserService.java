package com.example.avatars.service;

import com.example.avatars.dto.AvatarUploadResponse;
import com.example.avatars.dto.DeleteResponse;
import com.example.avatars.dto.UserDto;
import com.example.avatars.exception.ApiException;
import com.example.avatars.model.User;
import com.example.avatars.repository.UserRepository;
import com.example.avatars.socket.WebSocketSessionRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository users;
    private final FileStorageService storage;
    private final WebSocketSessionRegistry sockets;

    public UserService(UserRepository users, FileStorageService storage, WebSocketSessionRegistry sockets) {
        this.users = users;
        this.storage = storage;
        this.sockets = sockets;
    }

    public UserDto me(UUID userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> ApiException.fail(HttpStatus.UNAUTHORIZED, "Unauthorized", Map.of("auth", "Unauthorized")));
        return toUserDto(user);
    }

    public AvatarUploadResponse updateAvatar(UUID userId, MultipartFile avatar) {
        User user = users.findById(userId)
                .orElseThrow(() -> ApiException.fail(HttpStatus.UNAUTHORIZED, "Unauthorized", Map.of("auth", "Unauthorized")));

        var stored = storage.storeAvatar(userId, avatar);

        storage.deleteIfExists(user.getAvatarPath());

        user.setAvatarPath(stored.relativePath());
        user.setAvatarUrl(stored.publicUrl());
        users.save(user);

        sockets.notifyAvatarChanged(userId, user.getAvatarUrl());

        return new AvatarUploadResponse(user.getAvatarUrl());
    }

    public DeleteResponse deleteMe(UUID userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> ApiException.fail(HttpStatus.UNAUTHORIZED, "Unauthorized", Map.of("auth", "Unauthorized")));

        sockets.disconnectAll(userId);

        storage.deleteIfExists(user.getAvatarPath());

        users.delete(user);

        return new DeleteResponse(true);
    }

    private static UserDto toUserDto(User user) {
        return new UserDto(
                user.getId(),
                user.getNickname(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl()
        );
    }
}
