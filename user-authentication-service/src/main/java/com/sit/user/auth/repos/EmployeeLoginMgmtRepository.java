package com.sit.user.auth.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.user.auth.entity.EmployeeLoginEntity;

import java.util.Optional;

public interface EmployeeLoginMgmtRepository extends JpaRepository<EmployeeLoginEntity, Long> {

    Optional<EmployeeLoginEntity> findByUsernameIgnoreCase(String username);

    Optional<EmployeeLoginEntity> findByEmailIgnoreCase(String email);

    // Supports login using either username or email
    Optional<EmployeeLoginEntity> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);

    Optional<EmployeeLoginEntity> findByEmployeeEntityId(Long employeeId);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmployeeEntityId(Long employeeId);
}

