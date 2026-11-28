package com.sit.user.auth.service.impl;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sit.common.lib.enums.RoleEnum;
import com.sit.common.models.EmployeeLoginVO;
import com.sit.user.auth.entity.EmployeeEntity;
import com.sit.user.auth.entity.EmployeeLoginEntity;
import com.sit.user.auth.entity.RoleEntity;
import com.sit.user.auth.exception.BadRequestException;
import com.sit.user.auth.exception.DuplicateResourceException;
import com.sit.user.auth.exception.ResourceNotFoundException;
import com.sit.user.auth.mapper.EmployeeLoginMapper;
import com.sit.user.auth.repos.EmployeeLoginMgmtRepository;
import com.sit.user.auth.repos.EmployeeRepository;
import com.sit.user.auth.repos.RoleRepository;
import com.sit.user.auth.service.EmployeeLoginService;

@Service
@Transactional(readOnly = true)
public class EmployeeLoginServiceImpl implements EmployeeLoginService {

	private static final int MAX_FAILED_ATTEMPTS = 5;

	private final EmployeeLoginMgmtRepository loginRepository;
	private final EmployeeRepository employeeRepository;
	private final RoleRepository roleRepository;
	private final EmployeeLoginMapper loginMapper;
	private final PasswordEncoder passwordEncoder;

	public EmployeeLoginServiceImpl(EmployeeLoginMgmtRepository loginRepository, EmployeeRepository employeeRepository,
			RoleRepository roleRepository, EmployeeLoginMapper loginMapper, PasswordEncoder passwordEncoder ) {
		this.loginRepository = loginRepository;
		this.employeeRepository = employeeRepository;
		this.roleRepository = roleRepository;
		this.loginMapper = loginMapper;
		this.passwordEncoder = passwordEncoder;
	}

	// --- Core CRUD Operations ---

	@Override
	@Transactional
	public EmployeeLoginVO createEmployeeLogin(EmployeeLoginVO loginVO) {
		if (loginVO.getPassword() == null || loginVO.getPassword().isBlank()) {
			throw new BadRequestException("Initial password is required.");
		}

		// 1. Validate uniqueness constraints
		if (loginRepository.existsByEmployeeEntityId(loginVO.getEmployeeId())) {
			throw new DuplicateResourceException(
					"Login account already exists for employee ID: " + loginVO.getEmployeeId());
		}
		if (loginRepository.existsByUsernameIgnoreCase(loginVO.getUsername().trim())) {
			throw new DuplicateResourceException("Username already taken: " + loginVO.getUsername());
		}
		if (loginRepository.existsByEmailIgnoreCase(loginVO.getEmail().trim())) {
			throw new DuplicateResourceException("Email already registered: " + loginVO.getEmail());
		}

		// 2. Fetch linked EmployeeEntity
		EmployeeEntity employee = employeeRepository.findById(loginVO.getEmployeeId()).orElseThrow(
				() -> new ResourceNotFoundException("Employee not found with id: " + loginVO.getEmployeeId()));

		// 3. Build EmployeeLoginEntity
		EmployeeLoginEntity entity = new EmployeeLoginEntity();
		entity.setEmployeeEntity(employee);
		entity.setUsername(loginVO.getUsername().trim());
		entity.setEmail(loginVO.getEmail().trim().toLowerCase());
		entity.setPasswordHash(passwordEncoder.encode(loginVO.getPassword()));
//		entity.setPasswordHash(loginVO.getPassword());	// Remove it once security is implemented
		entity.setEnabled(loginVO.isEnabled());
		entity.setAccountNonLocked(true);
		entity.setAccountNonExpired(true);
		entity.setCredentialsNonExpired(true);
		entity.setMustChangePassword(loginVO.isMustChangePassword());
		entity.setPasswordChangedAt(Instant.now());

		// 4. Resolve and attach roles (default to ROLE_USER if none provided)
		Set<RoleEntity> resolvedRoles = resolveRoles(loginVO.getRoles());
		entity.setRoles(resolvedRoles);

		EmployeeLoginEntity saved = loginRepository.save(entity);
		return loginMapper.mapEntityToVo(saved);
	}

	@Override
	public EmployeeLoginVO getLoginById(Long loginId) {
		return loginMapper.mapEntityToVo(findLoginOrThrow(loginId));
	}

	@Override
	public EmployeeLoginVO getLoginByEmployeeId(Long employeeId) {
		EmployeeLoginEntity login = loginRepository.findByEmployeeEntityId(employeeId)
				.orElseThrow(() -> new ResourceNotFoundException("Login not found for employee ID: " + employeeId));
		return loginMapper.mapEntityToVo(login);
	}

	@Override
	public EmployeeLoginVO getLoginByUsername(String username) {
		EmployeeLoginEntity login = loginRepository.findByUsernameIgnoreCase(username.trim())
				.orElseThrow(() -> new ResourceNotFoundException("Login not found for username: " + username));
		return loginMapper.mapEntityToVo(login);
	}

	@Override
	public List<EmployeeLoginVO> getAllLogins() {
		return loginRepository.findAll().stream().map(loginMapper::mapEntityToVo).toList();
	}

	@Override
	@Transactional
	public void deleteLogin(Long loginId) {
		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		loginRepository.delete(login);
	}

	// --- Account Status & Security Operations ---

	@Override
	@Transactional
	public EmployeeLoginVO updateAccountStatus(Long loginId, boolean enabled) {
		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		login.setEnabled(enabled);
		return loginMapper.mapEntityToVo(loginRepository.save(login));
	}

	@Override
	@Transactional
	public EmployeeLoginVO unlockAccount(Long loginId) {
		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		login.setAccountNonLocked(true);
		login.setFailedLoginAttempts(0);
		login.setLockTime(null);
		return loginMapper.mapEntityToVo(loginRepository.save(login));
	}

	@Override
	@Transactional
	public void changePassword(Long loginId, String currentPassword, String newPassword) {
		if (newPassword == null || newPassword.length() < 8) {
			throw new BadRequestException("New password must be at least 8 characters long.");
		}

		EmployeeLoginEntity login = findLoginOrThrow(loginId);

		if (!passwordEncoder.matches(currentPassword, login.getPasswordHash())) {
			throw new BadRequestException("Current password is incorrect.");
		}

		if (passwordEncoder.matches(newPassword, login.getPasswordHash())) {
			throw new BadRequestException("New password must be different from the current password.");
		}

		login.setPasswordHash(passwordEncoder.encode(newPassword));
//		login.setPasswordHash(newPassword);	// Remove it and uncomment above code once security is implemented
		login.setPasswordChangedAt(Instant.now());
		login.setMustChangePassword(false);
		loginRepository.save(login);
	}

	@Override
	@Transactional
	public void resetPasswordByAdmin(Long loginId, String temporaryPassword) {
		if (temporaryPassword == null || temporaryPassword.length() < 8) {
			throw new BadRequestException("Temporary password must be at least 8 characters long.");
		}

		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		login.setPasswordHash(passwordEncoder.encode(temporaryPassword));
//		login.setPasswordHash(temporaryPassword);	// Remove it and uncomment above line once security is implemented
		login.setPasswordChangedAt(Instant.now());
		login.setMustChangePassword(true); // Forces user to update password on next login
		login.setAccountNonLocked(true);
		login.setFailedLoginAttempts(0);
		login.setLockTime(null);
		loginRepository.save(login);
	}

	// --- Role Management Operations ---

	@Override
	@Transactional
	public EmployeeLoginVO assignRoles(Long loginId, Set<String> roleNames) {
		if (roleNames == null || roleNames.isEmpty()) {
			throw new BadRequestException("At least one role name must be provided.");
		}

		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		Set<RoleEntity> rolesToAdd = resolveRoles(roleNames);
		login.getRoles().addAll(rolesToAdd);

		return loginMapper.mapEntityToVo(loginRepository.save(login));
	}

	@Override
	@Transactional
	public EmployeeLoginVO removeRole(Long loginId, String roleName) {
		EmployeeLoginEntity login = findLoginOrThrow(loginId);
		RoleEnum roleEnum = RoleEnum.getRoleEnum(roleName);
		String formatted = roleEnum.toString();

		boolean removed = login.getRoles().removeIf(r -> r.getRoleName().getDisplayName().equalsIgnoreCase(formatted));
		if (!removed) {
			throw new ResourceNotFoundException("User does not hold role: " + formatted);
		}

		if (login.getRoles().isEmpty()) {
			throw new BadRequestException("An account must retain at least one role.");
		}

		return loginMapper.mapEntityToVo(loginRepository.save(login));
	}

	// --- Internal Authentication Audit Hooks ---

	@Override
	@Transactional
	public void recordSuccessfulLogin(String usernameOrEmail, String clientIp) {
		loginRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(usernameOrEmail, usernameOrEmail).ifPresent(login -> {
			login.setFailedLoginAttempts(0);
			login.setLockTime(null);
			login.setLastLoginAt(Instant.now());
			login.setLastLoginIp(clientIp);
			loginRepository.save(login);
		});
	}

	@Override
	@Transactional
	public void recordFailedLoginAttempt(String usernameOrEmail) {
		loginRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(usernameOrEmail, usernameOrEmail).ifPresent(login -> {
			int attempts = login.getFailedLoginAttempts() + 1;
			login.setFailedLoginAttempts(attempts);
			if (attempts >= MAX_FAILED_ATTEMPTS) {
				login.setAccountNonLocked(false);
				login.setLockTime(Instant.now());
			}
			loginRepository.save(login);
		});
	}

	// **********************************************************************************************
	// ********************************** Helper Methods ********************************************
	// **********************************************************************************************
	
	private EmployeeLoginEntity findLoginOrThrow(Long loginId) {
		return loginRepository.findById(loginId)
				.orElseThrow(() -> new ResourceNotFoundException("Employee login not found with id: " + loginId));
	}

	private Set<RoleEntity> resolveRoles(Set<String> roleNames) {
		
		Set<RoleEntity> roles = new HashSet<>();
		
		if (roleNames == null || roleNames.isEmpty()) {
			RoleEnum roleEnum = RoleEnum.getRoleEnum("USER");
			RoleEntity defaultRole = roleRepository.findByRoleName(roleEnum).orElseThrow(
					() -> new ResourceNotFoundException("Default role ROLE_USER not configured in database."));
			roles.add(defaultRole);
			return roles;
		}
		
		for (String name : roleNames) {
			RoleEnum roleEnum = RoleEnum.getRoleEnum(name);
//			String formatted = roleEnum.toString();
			RoleEntity role = roleRepository.findByRoleName(roleEnum)
					.orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleEnum.name()));
			roles.add(role);
		}
		
		return roles;
	}
}
