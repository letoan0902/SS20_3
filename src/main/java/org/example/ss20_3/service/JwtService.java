package org.example.ss20_3.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.ss20_3.entity.AppUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    @Value("${app.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    public String generateAccessToken(AppUser user, Long tokenId) {
        return generateToken(user, "access", accessTokenExpirationMs, tokenId);
    }

    public String generateRefreshToken(AppUser user) {
        return generateToken(user, "refresh", refreshTokenExpirationMs, null);
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractTokenId(String token) {
        return Optional.ofNullable(extractAllClaims(token).get("token_id"))
                .filter(Number.class::isInstance)
                .map(Number.class::cast)
                .map(Number::longValue)
                .orElse(null);
    }

    public boolean isAccessTokenValid(String token, AppUser user) {
        return isTokenValid(token, user, "access");
    }

    public boolean isRefreshTokenValid(String token, AppUser user) {
        return isTokenValid(token, user, "refresh");
    }

    private String generateToken(AppUser user, String tokenType, long expirationMs, Long tokenId) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("token_type", tokenType)
                .claim("token_id", tokenId)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    private boolean isTokenValid(String token, AppUser user, String expectedTokenType) {
        try {
            Claims claims = extractAllClaims(token);
            return user.getUsername().equals(claims.getSubject())
                    && expectedTokenType.equals(claims.get("token_type", String.class))
                    && claims.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
