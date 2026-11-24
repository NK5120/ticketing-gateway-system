package com.sit.user.auth.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.models.ApiResponse;
import com.sit.common.models.EmployeeVO;
import com.sit.user.auth.exception.BadRequestException;
import com.sit.user.auth.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // --- Core CRUD Endpoints ---

    @PostMapping("/add-employee")
    public ResponseEntity<ApiResponse<EmployeeVO>> addEmployee(@Valid @RequestBody EmployeeVO employeeVO) {
        EmployeeVO created = employeeService.addEmployee(employeeVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<EmployeeVO>("Employee successfully created.", null, created));
    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeVO>> getEmployeeById(@PathVariable Long employeeId) {
    	
    	EmployeeVO empVO = employeeService.getEmployeeById(employeeId);
        return ResponseEntity.ok(new ApiResponse<EmployeeVO>("SUCCESS", "Employee found with Id: " + employeeId, empVO));
    }

    @GetMapping("view-employees")
    public ResponseEntity<ApiResponse<EmployeeVO>> getAllEmployees() {
    	List<EmployeeVO> empVOs = employeeService.getAllEmployees();
        return ResponseEntity.ok(new ApiResponse<EmployeeVO>("SUCCESS", "Employee(s) found", empVOs));
    }

    @PutMapping("/update-employee/{id}")
    public ResponseEntity<ApiResponse<EmployeeVO>> updateEmployee(
            @PathVariable Long id, @Valid @RequestBody EmployeeVO request) {
    	
        // Ensure path ID matches payload ID if provided
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new BadRequestException("Path ID (" + id + ") does not match request body ID (" + request.getId() + ").");
        }
        
        EmployeeVO empVO = employeeService.updateEmployee(request);

        return ResponseEntity.ok(new ApiResponse<EmployeeVO>("SUCCESS", "Employee updated", empVO));
    }

    @DeleteMapping("/delete-employee/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    // --- Search & Filtering Endpoints ---

    @GetMapping("/manager/{managerId}")
    public ResponseEntity<ApiResponse<EmployeeVO>> getEmployeesByManager(@PathVariable Long managerId) {
    	
    	List<EmployeeVO> empVOs = employeeService.getEmployeesByManager(managerId);
        return ResponseEntity.ok(new ApiResponse<EmployeeVO>("SUCCESS", "Employee(s) found", empVOs));
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<ApiResponse<EmployeeVO>> getEmployeesByDepartment(@PathVariable String department) {
    	
    	List<EmployeeVO> empVOs = employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(new ApiResponse<EmployeeVO>("SUCCESS", "Employee(s) found", empVOs));
    }

//    @GetMapping("/exists")
//    public ResponseEntity<Map<String, Boolean>> existsByEmail(@RequestParam String email) {
//        boolean exists = employeeService.existsByEmail(email);
//        return ResponseEntity.ok(Map.of("exists", exists));
//    }
}

