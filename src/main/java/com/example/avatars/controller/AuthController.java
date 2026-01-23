package com.example.avatars.controller;

import com.example.avatars.dto.AuthResponseDto;
import com.example.avatars.dto.LoginRequest;
import com.example.avatars.dto.RefreshRequest;
import com.example.avatars.dto.RegisterRequest;
import com.example.avatars.jsend.JSend;
import com.example.avatars.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<JSend<AuthResponseDto>> register(@Valid @RequestBody RegisterRequest req) {
        AuthResponseDto data = auth.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(JSend.success(data));
    }

    @PostMapping("/login")
    public ResponseEntity<JSend<AuthResponseDto>> login(@Valid @RequestBody LoginRequest req) {
        AuthResponseDto data = auth.login(req);
        return ResponseEntity.ok(JSend.success(data));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JSend<AuthResponseDto>> refresh(@Valid @RequestBody RefreshRequest req) {
        AuthResponseDto data = auth.refresh(req);
        return ResponseEntity.ok(JSend.success(data));
    }
}
