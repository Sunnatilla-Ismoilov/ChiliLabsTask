package com.example.avatars.dto;

public record AuthResponseDto(
        UserDto user,
        TokenPairDto tokens
) {}
