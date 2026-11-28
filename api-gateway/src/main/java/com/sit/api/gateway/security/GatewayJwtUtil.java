package com.sit.api.gateway.security;

import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class GatewayJwtUtil {

	private final SecretKey signingKey;

	public GatewayJwtUtil(@Value("${jwt.secret}") String secret) {
		this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public Claims validateAndExtractClaims(String token) throws JwtException {
		
		return Jwts.parser()
				.verifyWith(signingKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public List<String> extractRoles(Claims claims) {
		Object roles = claims.get("roles");
		if (roles instanceof List<?> list) {
			return list.stream()
					.map(Object::toString)
					.map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
					.toList();
		}
		
//		return Collections.emptyList();
		return List.of();
	}

}
