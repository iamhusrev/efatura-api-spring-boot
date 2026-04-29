package com.efatura.controller;

import com.efatura.model.dto.request.LoginRequest;
import com.efatura.model.dto.response.TokenResponse;
import com.efatura.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "eArşiv giriş/çıkış işlemleri")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Kullanıcı adı ve şifre ile giriş yap")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.getUsername(), request.getPassword()));
    }

    @PostMapping("/test-credentials")
    @Operation(summary = "Test ortamı için otomatik credential al ve giriş yap")
    public ResponseEntity<TokenResponse> loginWithTestCredentials() {
        return ResponseEntity.ok(authService.loginWithTestCredentials());
    }

    @PostMapping("/logout")
    @Operation(summary = "Çıkış yap")
    public ResponseEntity<Void> logout(@RequestHeader("X-Earsiv-Token") String token) {
        authService.logout(token);
        return ResponseEntity.noContent().build();
    }
}
