package com.sit.api.gateway.security;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * This filter runs before Spring Security's authorization checks. It validates the Bearer token, sets the
 * SecurityContextHolder , strips any client-supplied X-Auth-* headers to prevent header spoofing, and 
 * injects verified XAuth-User and X-Auth-Roles headers into the request forwarded to downstream services.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
	private static final String BLACKLIST_PREFIX = "blacklist:";
	
	private final GatewayJwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;

	public JwtAuthenticationFilter(GatewayJwtUtil jwtUtil, StringRedisTemplate redisTemplate) {
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			// Strip spoofed headers even on unauthenticated requests
			filterChain.doFilter(new IdentityHeaderRequestWrapper(request, null, null), response);
			return;
		}
		
		String token = authHeader.substring(7);
		try {
			
			Claims claims = jwtUtil.validateAndExtractClaims(token);
			
			// Check if this token's JTI has been blacklisted in Redis upon logout
            String jwt_id = claims.getId();
            if (jwt_id != null && Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jwt_id))) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Token has been logged out\"}");
                return;
            }
			
			String username = claims.getSubject();
			List<String> roles = jwtUtil.extractRoles(claims);
			List<SimpleGrantedAuthority> authorities = roles.stream().map(SimpleGrantedAuthority::new).toList();
			
			UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, null,
					authorities);
			
			SecurityContextHolder.getContext().setAuthentication(authentication);
			
			// Forward verified user & roles to downstream microservices
			HttpServletRequest wrappedRequest = new IdentityHeaderRequestWrapper(request, username, String.join(",", roles));
			
			filterChain.doFilter(wrappedRequest, response);

		} catch (JwtException | IllegalArgumentException ex) {
			SecurityContextHolder.clearContext();
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Invalid or expired JWT token\"}");
		}
	}

	/**
	 * Wraps HttpServletRequest to overwrite/inject X-Auth-User and X-Auth-Roles
	 * while blocking any external client attempt to spoof those headers.
	 */
	private static class IdentityHeaderRequestWrapper extends HttpServletRequestWrapper {
		
		private final Map<String, String> customHeaders = new HashMap<>();

		public IdentityHeaderRequestWrapper(HttpServletRequest request, String username, String roles) {
			super(request);
			if (username != null)
				customHeaders.put("X-Auth-User", username);
			if (roles != null)
				customHeaders.put("X-Auth-Roles", roles);
		}

		private boolean isManagedHeader(String name) {
			return "X-Auth-User".equalsIgnoreCase(name) || "X-Auth-Roles".equalsIgnoreCase(name);
		}

		@Override
		public String getHeader(String name) {
			
			for (Map.Entry<String, String> entry : customHeaders.entrySet()) {
				if (entry.getKey().equalsIgnoreCase(name))
					return entry.getValue();
			}
			
			if (isManagedHeader(name)) {
				return null;
			}
			
			return super.getHeader(name);
		}

		@Override
		public Enumeration<String> getHeaders(String name) {
			
			for (Map.Entry<String, String> entry : customHeaders.entrySet()) {
				if (entry.getKey().equalsIgnoreCase(name)) {
					return Collections.enumeration(List.of(entry.getValue()));
				}
			}
			
			if (isManagedHeader(name)) {
				return Collections.emptyEnumeration();
			}
			
			return super.getHeaders(name);
		}

		@Override
		public Enumeration<String> getHeaderNames() {
			Set<String> names = new LinkedHashSet<>();
			Enumeration<String> original = super.getHeaderNames();
			
			while (original.hasMoreElements()) {
				String n = original.nextElement();
				if (!isManagedHeader(n)) {
					names.add(n);
				}
			}
			
			names.addAll(customHeaders.keySet());
			
			return Collections.enumeration(names);
		}
	}
	
}
