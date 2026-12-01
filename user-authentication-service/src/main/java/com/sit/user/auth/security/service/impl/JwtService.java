package com.sit.user.auth.security.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long expirationMs;

	public JwtService(@Value("${jwt.secret}") String secret, 
			@Value("${jwt.expiration-ms:1800000}") long expirationMs) {
		
		this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;	// Default 30 minutes (in ms)
	}

	// 1. Updated Login Token Generation with unique JTI
	public String generateToken(String username, List<String> roles) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + expirationMs);
		
		return Jwts.builder()
				.id(UUID.randomUUID().toString())
				.subject(username)
				.claim("roles", roles) // e.g., ["ADMIN"] or ["EMPLOYEE"]
				.issuedAt(now)
				.expiration(expiry)
				.signWith(signingKey)
				.compact();
	}
	
	// Overloaded generateToken(Authentication authentication) method
	public String generateToken(String username, Collection<? extends GrantedAuthority> authorities) {
		
		List<String> roles = authorities.stream().map(GrantedAuthority::getAuthority)
				.filter(auth -> auth != null && auth.startsWith("ROLE_")).toList();

		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + expirationMs);

		return Jwts.builder()
				.id(UUID.randomUUID().toString())
				.subject(username)
				.claim("roles", roles)
				.issuedAt(now)
				.expiration(expiryDate)
				.signWith(signingKey)
				.compact();
	}

    // 2. Parse claims from an incoming JWT
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 3. Extract unique token ID (jti)
    public String extractUniqueTokenId(String token) {
        return extractAllClaims(token).getId();
    }

    // 4. Calculate remaining lifetime in milliseconds so Redis auto-deletes expired keys
    public long getRemainingExpirationMs(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }
    
}
