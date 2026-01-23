package com.example.avatars.security;

import com.example.avatars.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;
import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static UUID requireUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Unauthorized", Map.of("auth", "Unauthorized"));
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UUID uuid) {
            return uuid;
        }
        if (principal instanceof String s) {
            return UUID.fromString(s);
        }
        throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Unauthorized", Map.of("auth", "Unauthorized"));
    }
}
