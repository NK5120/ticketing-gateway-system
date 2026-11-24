package com.sit.user.auth.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.user.auth.entity.EmployeeEntity;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {

//	boolean existsByEmail(String email);
    List<EmployeeEntity> findByManagerId(Long managerId);
    List<EmployeeEntity> findByDepartmentIgnoreCase(String department);
    
}
