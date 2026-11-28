package com.sit.user.auth.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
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
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> createEmployeeLogin(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@Valid @RequestBody EmployeeLoginVO loginVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        EmployeeLoginVO created = loginService.createEmployeeLogin(loginVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee login created successfully.", created));
    }

    @GetMapping("/viewloginby-loginid/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginById(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginById(loginId);
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewloginby-employeeid/{employeeId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginByEmployeeId(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long employeeId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginByEmployeeId(employeeId);
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewloginby-username/{username}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getLoginByUsername(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable String username) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO employeeLoginVO = loginService.getLoginByUsername(username);
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee login found.", employeeLoginVO));
    }

    @GetMapping("/viewlogins")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> getAllLogins(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	List<EmployeeLoginVO> employeeLoginList = loginService.getAllLogins();
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employees login information.", employeeLoginList));
    }

    @DeleteMapping("/delete-login/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> deleteLogin(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
        loginService.deleteLogin(loginId);
        
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employees login deleted successfully."));
    }

    // *******************************************************************************************************
    // ******************* Account Status & Password Management Endpoints ************************************
    // *******************************************************************************************************

    @PatchMapping("/update-status/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> updateAccountStatus(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId, @RequestParam boolean enabled) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO updatedEmployeeLoginVO = loginService.updateAccountStatus(loginId, enabled);
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employees login information.", updatedEmployeeLoginVO));
    }

    @PatchMapping("/unlock/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> unlockAccount(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO unlockedEmployeeLoginVO = loginService.unlockAccount(loginId);
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employees login information.", unlockedEmployeeLoginVO));
    }

    @PatchMapping("/change-password/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> changePassword(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId, @RequestBody Map<String, String> payload) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        loginService.changePassword(
                loginId,
                payload.get("currentPassword"),
                payload.get("newPassword")
        );
        
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Password updated successfully."));
    }

    @PatchMapping("/reset-password/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> resetPasswordByAdmin(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId, @RequestBody Map<String, String> payload) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        loginService.resetPasswordByAdmin(loginId, payload.get("temporaryPassword"));
        
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Temporary password set. User must change password at next login."));
    }

    // *******************************************************************************************************
    // ********************************* Role Management Endpoints *******************************************
    // *******************************************************************************************************

    @PostMapping("/assign-roles/{loginId}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> assignRoles(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId, @RequestBody Set<String> roleNames) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO employeeLoginVO = loginService.assignRoles(loginId, roleNames);
    	
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee role(s) assigned successfully.", employeeLoginVO));
    }

    @DeleteMapping("/removeroleby-rolename/{loginId}/{roleName}")
    public ResponseEntity<ApiResponse<EmployeeLoginVO>> removeRole(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long loginId, @PathVariable String roleName) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	EmployeeLoginVO employeeLoginVO = loginService.removeRole(loginId, roleName);
    	
        return ResponseEntity.ok(new ApiResponse<EmployeeLoginVO>("SUCCESS", "Employee role deleted successfully.", employeeLoginVO));
    }
}
