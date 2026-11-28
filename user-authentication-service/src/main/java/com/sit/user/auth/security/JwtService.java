package com.sit.user.auth.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long expirationMs;

	public JwtService(@Value("${jwt.secret}") String secret, 
			@Value("${jwt.expiration-ms}") long expirationMs) {
		
		this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
		this.expirationMs = expirationMs;
	}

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
}
