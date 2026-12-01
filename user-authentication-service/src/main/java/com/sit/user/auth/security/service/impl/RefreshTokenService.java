package com.sit.user.auth.security.service.impl;

import java.time.Duration;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefreshTokenService {

	private static final String REFRESH_PREFIX = "refresh:";
    private static final String FAMILY_PREFIX = "refresh_family:";

    private final StringRedisTemplate redisTemplate;

    @Value("${jwt.refresh-expiration-ms:86400000}") // 24 hours default
    private long refreshExpirationMs;

    public RefreshTokenService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public record RotationResult(String username, String newRefreshToken) {}

    // 1. Called on /login: starts a new session family and issues the first refresh token
    public String createRefreshToken(String username) {
    	
        String familyId = UUID.randomUUID().toString();
        String refreshToken = UUID.randomUUID().toString();
        Duration ttl = Duration.ofMillis(refreshExpirationMs);

        redisTemplate.opsForValue().set(REFRESH_PREFIX + refreshToken, username + ":" + familyId, ttl);
        redisTemplate.opsForValue().set(FAMILY_PREFIX + familyId, refreshToken, ttl);

        return refreshToken;
    }

    // 2. Called on /refresh: validates single-use token, detects replay, and issues a new token
    public RotationResult rotateRefreshToken(String existingRefreshToken) {
    	
        if (existingRefreshToken == null || existingRefreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refresh token is required");
        }

        String tokenKey = REFRESH_PREFIX + existingRefreshToken;
        String storedValue = redisTemplate.opsForValue().get(tokenKey);

        if (storedValue == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token");
        }

        String[] parts = storedValue.split(":", 2);
        String username = parts[0];
        String familyId = parts[1];

        String familyKey = FAMILY_PREFIX + familyId;
        String latestValidToken = redisTemplate.opsForValue().get(familyKey);

        // Replay attack check: token existed, but a newer token was already rotated for this family
        if (!existingRefreshToken.equals(latestValidToken)) {
            redisTemplate.delete(tokenKey);
            if (latestValidToken != null) {
                redisTemplate.delete(REFRESH_PREFIX + latestValidToken);
            }
            redisTemplate.delete(familyKey);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token reuse detected. Session revoked.");
        }

        // Valid rotation: delete old refresh token and issue a new one under the same family
        redisTemplate.delete(tokenKey);

        String newRefreshToken = UUID.randomUUID().toString();
        Duration ttl = Duration.ofMillis(refreshExpirationMs);

        redisTemplate.opsForValue().set(REFRESH_PREFIX + newRefreshToken, username + ":" + familyId, ttl);
        redisTemplate.opsForValue().set(familyKey, newRefreshToken, ttl);

        return new RotationResult(username, newRefreshToken);
    }

    // 3. Called on /logout: invalidates the entire refresh token family immediately
    public void revokeRefreshToken(String refreshToken) {
    	
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        
        String tokenKey = REFRESH_PREFIX + refreshToken;
        String storedValue = redisTemplate.opsForValue().get(tokenKey);
        
        if (storedValue != null && storedValue.contains(":")) {
            String familyId = storedValue.split(":", 2)[1];
            redisTemplate.delete(FAMILY_PREFIX + familyId);
        }
        
        redisTemplate.delete(tokenKey);
    }
    
}
