package com.sit.user.auth.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.models.ApiResponse;
import com.sit.common.models.EmployeeLoginVO;
import com.sit.user.auth.service.EmployeeLoginService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/employee/logins")
public class EmployeeLoginController {

    private final EmployeeLoginService loginService;

    public EmployeeLoginController(EmployeeLoginService loginService) {
        this.loginService = loginService;
    }

    // *******************************************************************************************************
    // *************************************** Core CRUD Endpoints *******************************************
    // *******************************************************************************************************

    @PostMapping("/add-employee-login")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> createEmployeeLogin(@Valid @RequestBody EmployeeLoginVO loginVO) {
        EmployeeLoginVO created = loginService.createEmployeeLogin(loginVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<>("SUCCESS", "Employee login created successfully.", created));
    }

    @GetMapping("/viewloginby-loginid/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginById(@PathVariable Long loginId) {
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginById(loginId);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewloginby-employeeid/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginByEmployeeId(@PathVariable Long employeeId) {
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginByEmployeeId(employeeId);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewloginby-username/{username}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginByUsername(@PathVariable String username) {
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginByUsername(username);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewlogins")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getAllLogins() {
    	
    	List<EmployeeLoginVO> employeeLoginList = loginService.getAllLogins();
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employees login information.", employeeLoginList));
    }

    @DeleteMapping("/delete-login/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> deleteLogin(@PathVariable Long loginId) {
        loginService.deleteLogin(loginId);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employees login deleted successfully.", null));
    }

    // *******************************************************************************************************
    // ******************* Account Status & Password Management Endpoints ************************************
    // *******************************************************************************************************

    @PatchMapping("/update-status/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> updateAccountStatus(
            @PathVariable Long loginId,
            @RequestParam boolean enabled) {
    	
    	EmployeeLoginVO updatedEmployeeLoginVO = loginService.updateAccountStatus(loginId, enabled);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employees login information.", updatedEmployeeLoginVO));
    }

    @PatchMapping("/unlock/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> unlockAccount(@PathVariable Long loginId) {
    	
    	EmployeeLoginVO unlockedEmployeeLoginVO = loginService.unlockAccount(loginId);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employees login information.", unlockedEmployeeLoginVO));
    }

    @PatchMapping("/change-password/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> changePassword(
            @PathVariable Long loginId,
            @RequestBody Map<String, String> payload) {
    	
        loginService.changePassword(
                loginId,
                payload.get("currentPassword"),
                payload.get("newPassword")
        );
        
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Password updated successfully.", null));
    }

    @PatchMapping("/reset-password/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> resetPasswordByAdmin(
            @PathVariable Long loginId,
            @RequestBody Map<String, String> payload) {
    	
        loginService.resetPasswordByAdmin(loginId, payload.get("temporaryPassword"));
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Temporary password set. User must change password at next login.", null));
    }

    // *******************************************************************************************************
    // ********************************* Role Management Endpoints *******************************************
    // *******************************************************************************************************

    @PostMapping("/assign-roles/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> assignRoles(
            @PathVariable Long loginId,
            @RequestBody Set<String> roleNames) {
    	
    	EmployeeLoginVO employeeLoginVO = loginService.assignRoles(loginId, roleNames);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employee role(s) assigned successfully.", employeeLoginVO));
    }

    @DeleteMapping("/removeroleby-rolename/{loginId}/{roleName}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> removeRole(
            @PathVariable Long loginId,
            @PathVariable String roleName) {
    	
    	EmployeeLoginVO employeeLoginVO = loginService.removeRole(loginId, roleName);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Employee role deleted successfully.", employeeLoginVO));
    }
}
