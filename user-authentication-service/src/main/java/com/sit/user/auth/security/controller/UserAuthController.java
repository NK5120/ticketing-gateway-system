package com.sit.user.auth.security.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sit.common.security.models.LoginRequest;
import com.sit.common.security.models.LoginResponse;
import com.sit.user.auth.security.JwtService;

@RestController
@RequestMapping("/user-auth")
public class UserAuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public UserAuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

//	public record LoginRequest(String username, String password) {
//	}
//
//	public record AuthResponse(String token, String username, List<String> roles) {
//	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

		Authentication auth = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		// Strip "ROLE_" prefix if Spring Security adds it, so claims store clean names
		// like "ADMIN"
		List<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.map(r -> r.startsWith("ROLE_") ? r.substring(5) : r).toList();

		String token = jwtService.generateToken(auth.getName(), roles);

		return ResponseEntity.ok(new LoginResponse(token, "Bearer", auth.getName(), roles));
	}

}
