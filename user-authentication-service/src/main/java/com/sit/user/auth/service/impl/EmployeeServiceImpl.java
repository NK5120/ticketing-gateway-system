package com.sit.user.auth.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sit.common.models.EmployeeVO;
import com.sit.user.auth.entity.EmployeeEntity;
import com.sit.user.auth.exception.BadRequestException;
import com.sit.user.auth.exception.DuplicateResourceException;
import com.sit.user.auth.exception.ResourceNotFoundException;
import com.sit.user.auth.mapper.EmployeeMapper;
import com.sit.user.auth.repos.EmployeeRepository;
import com.sit.user.auth.service.EmployeeService;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    // --- Core CRUD Operations ---

    @Override
    @Transactional
    public EmployeeVO addEmployee(EmployeeVO employeeVO) {
//        if (employeeRepository.existsByEmail(employeeVO.getEmail())) {
//            throw new DuplicateResourceException("Employee already exists with email: " + employeeVO.getEmail());
//        }

        EmployeeEntity employee = employeeMapper.mapVoToEntity(employeeVO);
        EmployeeEntity savedEmployee = employeeRepository.save(employee);
        
        return employeeMapper.mapEntityToVo(savedEmployee);
    }

    @Override
    public EmployeeVO getEmployeeById(Long employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        return employeeMapper.mapEntityToVo(employee);
    }

    @Override
    public List<EmployeeVO> getAllEmployees() {
    	return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::mapEntityToVo)
                .toList();
    }

    @Override
    @Transactional
    public EmployeeVO updateEmployee(EmployeeVO employeeVO) {
        if (employeeVO.getId() == null) {
            throw new BadRequestException("Employee ID is required for update.");
        }

        EmployeeEntity existingEmployee = employeeRepository.findById(employeeVO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeVO.getId()));

        // Check email uniqueness only if the email was changed
//        if (!existingEmployee.getEmail().equalsIgnoreCase(employeeVO.getEmail())
//                && employeeRepository.existsByEmail(employeeVO.getEmail())) {
//            throw new DuplicateResourceException("Email already in use: " + employeeVO.getEmail());
//        }

        employeeMapper.updateExistingEmployeeEntity(employeeVO, existingEmployee);

        EmployeeEntity updatedEmployee = employeeRepository.save(existingEmployee);
        return employeeMapper.mapEntityToVo(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        EmployeeEntity employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        employeeRepository.delete(employee);
    }

    // --- Search & Filtering Operations ---

    @Override
    public List<EmployeeVO> getEmployeesByManager(Long managerId) {
        if (!employeeRepository.existsById(managerId)) {
            throw new ResourceNotFoundException("Manager not found with id: " + managerId);
        }

        return employeeRepository.findByManagerId(managerId)
                .stream()
                .map(employeeMapper::mapEntityToVo)
                .toList();
    }

    @Override
    public List<EmployeeVO> getEmployeesByDepartment(String department) {
        if (department == null || department.isBlank()) {
            throw new BadRequestException("Department name must not be empty.");
        }

        return employeeRepository.findByDepartmentIgnoreCase(department.trim())
                .stream()
                .map(employeeMapper::mapEntityToVo)
                .toList();
    }

//    @Override
//    public boolean existsByEmail(String email) {
//        if (email == null || email.isBlank()) {
//            return false;
//        }
//        return employeeRepository.existsByEmail(email.trim());
//    }

}

