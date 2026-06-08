package org.example.ss20_3.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss20_3.dto.AuthRequest;
import org.example.ss20_3.dto.AuthResponse;
import org.example.ss20_3.dto.RefreshTokenRequest;
import org.example.ss20_3.entity.AppUser;
import org.example.ss20_3.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication) {
        authService.logout((AppUser) authentication.getPrincipal());
        return ResponseEntity.noContent().build();
    }
}
