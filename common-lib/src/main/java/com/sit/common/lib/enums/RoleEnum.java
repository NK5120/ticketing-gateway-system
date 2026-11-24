package com.sit.common.lib.enums;

public enum RoleEnum {
	
	USER("ROLE_USER", "User"), 
	ADMIN("ROLE_ADMIN", "Admin"), 
	MANAGER("ROLE_MANAGER", "Manager");

	private final String authority;
	private final String displayName;

	RoleEnum(String authority, String roleName) {
		this.authority = authority;
		this.displayName = roleName;
	}

	public String getAuthority() {
		return authority;
	}

	public String getDisplayName() {
		return displayName;
	}

	/**
	 * Does not matter displayName comes as USER/User/user, it will process it and will return RoleEnum
	 * 
	 * @param displayName
	 * @return
	 */
	public static RoleEnum getRoleEnum(String displayName) {
		
		if (displayName == null || displayName.isBlank()) {
			throw new IllegalArgumentException("Role name cannot be null or empty");
		}

		return switch (displayName.trim().toLowerCase()) {
		case "user" -> USER;
		case "admin" -> ADMIN;
		case "manager" -> MANAGER;
		default -> throw new IllegalArgumentException("Unknown role name: " + displayName);
		};
		
	}
}
