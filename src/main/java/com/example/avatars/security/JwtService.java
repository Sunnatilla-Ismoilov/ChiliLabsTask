package com.example.avatars.security;

import com.example.avatars.config.AppProperties;
import com.example.avatars.exception.ApiException;
import com.example.avatars.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtService {

    private final AppProperties props;

    private SecretKey accessKey;
    private SecretKey refreshKey;

    public JwtService(AppProperties props) {
        this.props = props;
    }

    @PostConstruct
    void init() {
        String accessSecret = props.getJwt().getAccessSecret();
        String refreshSecret = props.getJwt().getRefreshSecret();

        if (accessSecret == null || accessSecret.length() < 32) {
            throw new IllegalStateException("app.jwt.access-secret must be at least 32 characters");
        }
        if (refreshSecret == null || refreshSecret.length() < 32) {
            throw new IllegalStateException("app.jwt.refresh-secret must be at least 32 characters");
        }

        this.accessKey = Keys.hmacShaKeyFor(accessSecret.getBytes(StandardCharsets.UTF_8));
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
    }

    public TokenPair issueTokens(User user) {
        long accessTtl = props.getJwt().getAccessTtlSeconds();
        long refreshTtl = props.getJwt().getRefreshTtlSeconds();

        String access = buildToken(user, "access", accessKey, accessTtl);
        String refresh = buildToken(user, "refresh", refreshKey, refreshTtl);

        return new TokenPair(access, accessTtl, refresh, refreshTtl);
    }

    public JwtPayload validateAccessToken(String token) {
        return validateToken(token, "access", accessKey);
    }

    public JwtPayload validateRefreshToken(String token) {
        return validateToken(token, "refresh", refreshKey);
    }

    private String buildToken(User user, String type, SecretKey key, long ttlSeconds) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(ttlSeconds);

        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("tv", user.getTokenVersion())
                .claim("typ", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    private JwtPayload validateToken(String token, String expectedType, SecretKey key) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            String type = claims.get("typ", String.class);
            Integer tv = claims.get("tv", Integer.class);

            if (subject == null || subject.isBlank()) {
                throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token", java.util.Map.of("auth", "Invalid token"));
            }
            if (!expectedType.equals(type)) {
                throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token type", java.util.Map.of("auth", "Invalid token type"));
            }
            if (tv == null) {
                throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token", java.util.Map.of("auth", "Invalid token"));
            }

            return new JwtPayload(UUID.fromString(subject), tv, type);
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.fail(HttpStatus.UNAUTHORIZED, "Invalid token", java.util.Map.of("auth", "Invalid token"));
        }
    }

    public record JwtPayload(UUID userId, int tokenVersion, String type) {}

    public record TokenPair(String accessToken, long accessExpiresInSeconds,
                            String refreshToken, long refreshExpiresInSeconds) {}
}
