package com.sit.user.auth.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.user.auth.entity.EmployeeLoginEntity;

public interface EmployeeLoginRepository extends JpaRepository<EmployeeLoginEntity, Long>{

	Optional<EmployeeLoginEntity> findByUsernameIgnoreCase(String username);

    // Supports login using either username or email
    Optional<EmployeeLoginEntity> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
	
}
