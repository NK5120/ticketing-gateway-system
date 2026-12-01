package com.sit.user.auth.security.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sit.common.security.models.LoginRequest;
import com.sit.common.security.models.LoginResponse;
import com.sit.common.security.models.LogoutResponse;
import com.sit.common.security.models.RefreshTokenRequest;
import com.sit.common.security.models.RefreshTokenResponse;
import com.sit.user.auth.security.service.impl.JwtService;
import com.sit.user.auth.security.service.impl.RefreshTokenService;
import com.sit.user.auth.security.service.impl.TokenBlacklistService;

@RestController
@RequestMapping("/user-auth")
public class UserAuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;


	public UserAuthController(AuthenticationManager authenticationManager, JwtService jwtService,
			TokenBlacklistService tokenBlacklistService, RefreshTokenService refreshTokenService, UserDetailsService userDetailsService) {
		
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.tokenBlacklistService = tokenBlacklistService;
		this.refreshTokenService = refreshTokenService;
		this.userDetailsService = userDetailsService;
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

		Authentication auth = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		// Strip "ROLE_" prefix if Spring Security adds it, so claims store clean names
		// like "ADMIN"
		List<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.filter(role -> role != null && role.startsWith("ROLE_"))
				.map(r -> r.startsWith("ROLE_") ? r.substring(5) : r).toList();

		String accessToken = jwtService.generateToken(auth.getName(), roles);
		String refreshToken = refreshTokenService.createRefreshToken(auth.getName());

		return ResponseEntity.ok(new LoginResponse(accessToken, refreshToken, "Bearer", auth.getName(), roles));
	}
	
	@PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(@RequestBody RefreshTokenRequest request) {
		
        RefreshTokenService.RotationResult rotation = refreshTokenService.rotateRefreshToken(request.refreshToken());

        // Reload user to ensure disabled/deleted users or updated roles are respected
        UserDetails userDetails = userDetailsService.loadUserByUsername(rotation.username());
        String newAccessToken = jwtService.generateToken(userDetails.getUsername(), userDetails.getAuthorities());

        return ResponseEntity.ok(new RefreshTokenResponse(newAccessToken, rotation.newRefreshToken()));
    }

    @PostMapping("/logout")
	public ResponseEntity<LogoutResponse> logout(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader, 
			@RequestBody(required = false) RefreshTokenRequest refreshTokenRequest) {

		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new LogoutResponse("ERROR", "Missing or invalid Authorization header"));
		}

		// 1. Blacklist current access token in Redis
        String accessToken = authHeader.substring(7);
		String jwt_id = jwtService.extractUniqueTokenId(accessToken);
		long remainingMs = jwtService.getRemainingExpirationMs(accessToken);

		tokenBlacklistService.blacklistToken(jwt_id, remainingMs);
		
		// 2. Revoke refresh token family in Redis so new access tokens cannot be minted
        if (refreshTokenRequest != null && refreshTokenRequest.refreshToken() != null) {
            refreshTokenService.revokeRefreshToken(refreshTokenRequest.refreshToken());
        }

		return ResponseEntity.ok(new LogoutResponse("SUCCESS", "Logged out successfully"));
	}

}
