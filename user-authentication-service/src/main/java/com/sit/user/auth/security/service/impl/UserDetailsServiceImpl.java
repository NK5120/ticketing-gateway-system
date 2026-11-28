package com.sit.user.auth.security.service.impl;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sit.user.auth.entity.EmployeeLoginEntity;
import com.sit.user.auth.repos.EmployeeLoginRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	private final EmployeeLoginRepository loginRepository;

	public UserDetailsServiceImpl(EmployeeLoginRepository loginRepository) {
		this.loginRepository = loginRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		EmployeeLoginEntity login = loginRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(username, username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		// Ensure every role starts with "ROLE_" so hasRole("ADMIN") matches "ROLE_ADMIN"
		List<SimpleGrantedAuthority> authorities = login.getRoles().stream().map(role -> {
			String roleName = role.getRoleName().getAuthority();
			return new SimpleGrantedAuthority(roleName);
		}).toList();
		
		return User.builder()
				.username(login.getUsername())
				.password(login.getPasswordHash()) // BCrypt hash from DB
				.disabled(!login.isEnabled())
				.authorities(authorities)
				.build();
	}

}
