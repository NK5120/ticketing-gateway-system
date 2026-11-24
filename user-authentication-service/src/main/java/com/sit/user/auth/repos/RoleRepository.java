package com.sit.user.auth.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.common.lib.enums.RoleEnum;
import com.sit.user.auth.entity.RoleEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

	boolean existsByRoleName(RoleEnum roleName);
	
	Optional<RoleEntity> findByRoleName(RoleEnum roleName);	// e.g. USER/ADMIN/MANAGER etc.
	
}
