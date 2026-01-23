package com.example.avatars.service;

import com.example.avatars.dto.*;
import com.example.avatars.exception.ApiException;
import com.example.avatars.model.User;
import com.example.avatars.repository.UserRepository;
import com.example.avatars.security.JwtService;
import com.example.avatars.util.IdentifierParser;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponseDto register(RegisterRequest req) {
        var parsed = IdentifierParser.parse(req.identifier());
        String identifier = parsed.normalized();

        if (users.countByAnyIdentifier(identifier) > 0) {
            throw ApiException.fail(HttpStatus.CONFLICT, "Identifier already in use", Map.of("identifier", "Already in use"));
        }

        User user = new User();
        switch (parsed.type()) {
            case EMAIL -> user.setEmail(identifier);
            case PHONE -> user.setPhone(identifier);
            case NICKNAME -> user.setNickname(identifier);
        }
        user.setPasswordHash(passwordEncoder.encode(req.password()));

        user = users.save(user);

        var tokens = jwtService.issueTokens(user);

        return new AuthResponseDto(
                toUserDto(user),
                toTokenDto(tokens)
        );
    }

    public AuthResponseDto login(LoginRequest req) {
        var parsed = IdentifierParser.parse(req.identifier());
        String identifier = parsed.normalized();

        User user = users.findByAnyIdentifier(identifier)
                .orElseThrow(() -> ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid credentials",
                        Map.of("auth", "Invalid identifier or password")));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid credentials",
                    Map.of("auth", "Invalid identifier or password"));
        }

        var tokens = jwtService.issueTokens(user);

        return new AuthResponseDto(
                toUserDto(user),
                toTokenDto(tokens)
        );
    }

    public AuthResponseDto refresh(RefreshRequest req) {
        var payload = jwtService.validateRefreshToken(req.refreshToken());

        User user = users.findById(payload.userId())
                .orElseThrow(() -> ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token", Map.of("auth", "Invalid token")));

        if (user.getTokenVersion() != payload.tokenVersion()) {
            throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token", Map.of("auth", "Invalid token"));
        }

        var tokens = jwtService.issueTokens(user);

        return new AuthResponseDto(
                toUserDto(user),
                toTokenDto(tokens)
        );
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

    private static TokenPairDto toTokenDto(JwtService.TokenPair tp) {
        return new TokenPairDto(
                "Bearer",
                tp.accessToken(),
                tp.accessExpiresInSeconds(),
                tp.refreshToken(),
                tp.refreshExpiresInSeconds()
        );
    }
}
