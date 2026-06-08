package org.example.ss20_3.service;

import lombok.RequiredArgsConstructor;
import org.example.ss20_3.dto.AuthRequest;
import org.example.ss20_3.dto.AuthResponse;
import org.example.ss20_3.dto.RefreshTokenRequest;
import org.example.ss20_3.entity.AppUser;
import org.example.ss20_3.entity.UserToken;
import org.example.ss20_3.exception.UnauthorizedException;
import org.example.ss20_3.repository.AppUserRepository;
import org.example.ss20_3.repository.UserTokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        String refreshToken = jwtService.generateRefreshToken(user);
        UserToken savedToken = userTokenRepository.save(UserToken.builder()
                .refreshToken(refreshToken)
                .revoked(false)
                .expired(false)
                .user(user)
                .build());
        String accessToken = jwtService.generateAccessToken(user, savedToken.getId());
        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        UserToken savedToken = userTokenRepository.findByRefreshToken(request.refreshToken())
                .filter(token -> !token.isExpired())
                .filter(token -> !token.isRevoked())
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid"));
        AppUser user = savedToken.getUser();
        if (!jwtService.isRefreshTokenValid(request.refreshToken(), user)) {
            savedToken.setExpired(true);
            userTokenRepository.save(savedToken);
            throw new UnauthorizedException("Refresh token is invalid");
        }
        String accessToken = jwtService.generateAccessToken(user, savedToken.getId());
        return new AuthResponse(accessToken, request.refreshToken());
    }

    @Transactional
    public void logout(AppUser user) {
        List<UserToken> revokedTokens = userTokenRepository.findAllByUserIdAndRevokedFalseAndExpiredFalse(user.getId())
                .stream()
                .map(token -> {
                    token.setRevoked(true);
                    return token;
                })
                .toList();
        userTokenRepository.saveAll(revokedTokens);
    }
}
