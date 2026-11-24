package com.sit.user.auth.service;

import java.util.Set;

import com.sit.common.models.RoleVO;

public interface RoleService {
	
	RoleVO addRole(RoleVO roleVO);
	RoleVO getRoleById(Long roleId);
	Set<RoleVO> getAllRoles();
	RoleVO updateRole(Long roleId, RoleVO roleVO);
	void deleteRole(Long roleId);
}
