package com.example.avatars.controller;

import com.example.avatars.dto.AvatarUploadResponse;
import com.example.avatars.dto.DeleteResponse;
import com.example.avatars.dto.UserDto;
import com.example.avatars.jsend.JSend;
import com.example.avatars.security.SecurityUtils;
import com.example.avatars.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/me")
    public ResponseEntity<JSend<UserDto>> me() {
        UUID userId = SecurityUtils.requireUserId();
        return ResponseEntity.ok(JSend.success(users.me(userId)));
    }

    @PostMapping(path = "/me/avatar", consumes = "multipart/form-data")
    public ResponseEntity<JSend<AvatarUploadResponse>> uploadAvatar(@RequestParam("avatar") MultipartFile avatar) {
        UUID userId = SecurityUtils.requireUserId();
        return ResponseEntity.ok(JSend.success(users.updateAvatar(userId, avatar)));
    }

    @DeleteMapping("/me")
    public ResponseEntity<JSend<DeleteResponse>> deleteMe() {
        UUID userId = SecurityUtils.requireUserId();
        return ResponseEntity.ok(JSend.success(users.deleteMe(userId)));
    }
}
