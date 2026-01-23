package com.example.avatars.dto;

import java.util.UUID;

public record UserDto(
        UUID id,
        String nickname,
        String email,
        String phone,
        String avatarUrl
) {}
