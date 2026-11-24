package com.sit.user.auth.service;

import java.util.List;

import com.sit.common.models.EmployeeVO;

public interface EmployeeService {

	// --- Core CRUD Operations ---

    EmployeeVO addEmployee(EmployeeVO employeeVO);

    EmployeeVO getEmployeeById(Long employeeId);

    List<EmployeeVO> getAllEmployees();

    EmployeeVO updateEmployee(EmployeeVO request);

    void deleteEmployee(Long id);


    // --- Search & Filtering Operations ---

    List<EmployeeVO> getEmployeesByManager(Long ManagerId);

    List<EmployeeVO> getEmployeesByDepartment(String department);

//    boolean existsByEmail(String email);
    
}
