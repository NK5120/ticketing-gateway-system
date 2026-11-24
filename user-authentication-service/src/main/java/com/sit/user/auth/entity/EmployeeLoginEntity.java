package com.sit.user.auth.entity;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employee_logins", indexes = { @Index(name = "idx_login_email", columnList = "EMAIL", unique = true),
		@Index(name = "idx_login_username", columnList = "USERNAME", unique = true),
		@Index(name = "idx_login_employee_id", columnList = "EMPLOYEE_ID", unique = true) })
public class EmployeeLoginEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "LOGIN_ID")
	private Long id;

	// Links to the Employee ID referenced in TicketEntity (CREATED_BY, ASSIGNEE, ACTION_BY)
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "EMPLOYEE_ID", nullable = false, unique = true, foreignKey = @ForeignKey(name = "EMPLOYEE_ID_FK"))
	private EmployeeEntity employeeEntity;

	// --- Authentication Credentials ---

	@Column(name = "USERNAME", nullable = false, unique = true, length = 50)
	private String username;

	@Column(name = "EMAIL", nullable = false, unique = true, length = 150)
	private String email;

	// Always store BCrypt/Argon2 hashed password, never plain text
	@Column(name = "PASSWORD_HASH", nullable = false, length = 255)
	private String passwordHash;

	// --- Spring Security Account Status Flags ---

	@Column(name = "IS_ACTIVE", nullable = false)
	private boolean enabled = true;

	@Column(name = "IS_ACCOUNT_NON_LOCKED", nullable = false)
	private boolean accountNonLocked = true;

	@Column(name = "IS_ACCOUNT_NON_EXPIRED", nullable = false)
	private boolean accountNonExpired = true;

	@Column(name = "IS_CREDENTIALS_NON_EXPIRED", nullable = false)
	private boolean credentialsNonExpired = true;

	// --- Brute-Force Protection & Password Lifecycle ---

	@Column(name = "FAILED_LOGIN_ATTEMPTS", nullable = false)
	private int failedLoginAttempts = 0;

	@Column(name = "LOCK_TIME")
	private Instant lockTime;

	@Column(name = "PASSWORD_CHANGED_AT")
	private Instant passwordChangedAt;

	@Column(name = "MUST_CHANGE_PASSWORD", nullable = false)
	private boolean mustChangePassword = false;

	// --- Session & Activity Tracking ---

	@Column(name = "LAST_LOGIN_AT")
	private Instant lastLoginAt;

	@Column(name = "LAST_LOGIN_IP", length = 45) // Supports both IPv4 and IPv6
	private String lastLoginIp;

	// --- Role-Based Access Control (RBAC) ---

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "employee_login_roles", 
		joinColumns = @JoinColumn(name = "LOGIN_ID_FK", referencedColumnName = "LOGIN_ID"), 
		inverseJoinColumns = @JoinColumn(name = "ROLE_ID_FK", referencedColumnName = "ROLE_ID"))
	private Set<RoleEntity> roles = new HashSet<>();

	// --- Audit Timestamps ---

	@CreationTimestamp
	@Column(name = "CREATED_AT", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "UPDATED_AT", nullable = false)
	private Instant updatedAt;

	public EmployeeLoginEntity() {
	}

	// --- Helper Methods for Role Management ---

	public void addRole(RoleEntity role) {
		this.roles.add(role);
	}

	public void removeRole(RoleEntity role) {
		this.roles.remove(role);
	}

	// --- Getters and Setters ---

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public EmployeeEntity getEmployeeEntity() {
		return employeeEntity;
	}

	public void setEmployeeEntity(EmployeeEntity employeeEntity) {
		this.employeeEntity = employeeEntity;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	public void setAccountNonLocked(boolean accountNonLocked) {
		this.accountNonLocked = accountNonLocked;
	}

	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}

	public void setAccountNonExpired(boolean accountNonExpired) {
		this.accountNonExpired = accountNonExpired;
	}

	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}

	public void setCredentialsNonExpired(boolean credentialsNonExpired) {
		this.credentialsNonExpired = credentialsNonExpired;
	}

	public int getFailedLoginAttempts() {
		return failedLoginAttempts;
	}

	public void setFailedLoginAttempts(int failedLoginAttempts) {
		this.failedLoginAttempts = failedLoginAttempts;
	}

	public Instant getLockTime() {
		return lockTime;
	}

	public void setLockTime(Instant lockTime) {
		this.lockTime = lockTime;
	}

	public Instant getPasswordChangedAt() {
		return passwordChangedAt;
	}

	public void setPasswordChangedAt(Instant passwordChangedAt) {
		this.passwordChangedAt = passwordChangedAt;
	}

	public boolean isMustChangePassword() {
		return mustChangePassword;
	}

	public void setMustChangePassword(boolean mustChangePassword) {
		this.mustChangePassword = mustChangePassword;
	}

	public Instant getLastLoginAt() {
		return lastLoginAt;
	}

	public void setLastLoginAt(Instant lastLoginAt) {
		this.lastLoginAt = lastLoginAt;
	}

	public String getLastLoginIp() {
		return lastLoginIp;
	}

	public void setLastLoginIp(String lastLoginIp) {
		this.lastLoginIp = lastLoginIp;
	}

	public Set<RoleEntity> getRoles() {
		return roles;
	}

	public void setRoles(Set<RoleEntity> roles) {
		this.roles = roles;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
