package com.sit.api.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.sit.api.gateway.security.JwtAuthenticationFilter;
import com.sit.common.lib.enums.RoleEnum;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class GatewaySecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;

	public GatewaySecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(AbstractHttpConfigurer::disable).httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// 1. Public Endpoints
						.requestMatchers(HttpMethod.POST, "/user-auth/login").permitAll()
						.requestMatchers(HttpMethod.POST, "/user-auth/refresh").permitAll()
						.requestMatchers("/user-auth/logout").authenticated()
						.requestMatchers("/actuator/**").permitAll()
						// 2. Admin-Only Endpoints
//						.requestMatchers("/employee/logins/**").hasRole("ADMIN")
//						.requestMatchers("/user/roles/**").hasRole("ADMIN")
						.requestMatchers("/employee/logins/**").hasRole(RoleEnum.ADMIN.toString())
						.requestMatchers("/user/roles/**").hasRole(RoleEnum.ADMIN.toString())
						// 3. Authenticated Endpoints (Any valid role)
						.requestMatchers("/employees/**").hasAnyRole(RoleEnum.ADMIN.toString(), RoleEnum.MANAGER.toString(), RoleEnum.USER.toString())
						.requestMatchers("/ticket/mgmt/**").hasAnyRole(RoleEnum.ADMIN.toString(), RoleEnum.MANAGER.toString(), RoleEnum.USER.toString())
						.requestMatchers("/ticket-history/**").hasAnyRole(RoleEnum.ADMIN.toString(), RoleEnum.MANAGER.toString(), RoleEnum.USER.toString())
						.requestMatchers("/notifications/**").hasAnyRole(RoleEnum.ADMIN.toString(), RoleEnum.MANAGER.toString(), RoleEnum.USER.toString())
						// 4. Deny everything else by default
						.anyRequest().authenticated())
				.exceptionHandling(ex -> ex.authenticationEntryPoint((req, res, authEx) -> {
					res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
					res.setContentType("application/json");
					res.getWriter()
							.write("{\"error\":\"Unauthorized\",\"message\":\"Missing or invalid Bearer token\"}");
				}).accessDeniedHandler((req, res, accessEx) -> {
					res.setStatus(HttpServletResponse.SC_FORBIDDEN);
					res.setContentType("application/json");
					res.getWriter()
							.write("{\"error\":\"Forbidden\",\"message\":\"Admin role required for this resource\"}");
				})).addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
	
	@Bean
	UserDetailsService userDetailsService() {
	    return username -> {
	        throw new UsernameNotFoundException("Local login is disabled on api-gateway");
	    };
	}

}
