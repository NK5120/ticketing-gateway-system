package com.sit.user.auth.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.models.ApiResponse;
import com.sit.common.models.RoleVO;
import com.sit.user.auth.exception.BadRequestException;
import com.sit.user.auth.service.RoleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/user/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping("add-role")
    public ResponseEntity<ApiResponse<RoleVO>> createRole(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@Valid @RequestBody RoleVO roleVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        RoleVO created = roleService.addRole(roleVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<RoleVO>("SUCCESS", "Role created successfully.", created));
    }

    @GetMapping("/view-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> getRoleById(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long id) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	RoleVO roleVO = roleService.getRoleById(id);
    	
        return ResponseEntity.ok(new ApiResponse<RoleVO>("SUCCESS", "Found role with id: " + roleVO.getId(), roleVO));
    }

    @GetMapping("/view-roles")
    public ResponseEntity<ApiResponse<RoleVO>> getAllRoles(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	Set<RoleVO> roles = roleService.getAllRoles();
    	
        return ResponseEntity.ok(new ApiResponse<RoleVO>("SUCCESS", "Found roles.", new ArrayList<>(roles)));
    }

    @PutMapping("/update-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> updateRole(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long id, @Valid @RequestBody RoleVO roleVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        if (roleVO.getId() != null && !id.equals(roleVO.getId())) {
            throw new BadRequestException("Path ID (" + id + ") does not match request body ID (" + roleVO.getId() + ").");
        }
        
        RoleVO updatedRoleVO = roleService.updateRole(id, roleVO);

        return ResponseEntity.ok(new ApiResponse<RoleVO>("SUCCESS", "Updated role successfully.", updatedRoleVO));
    }

    @DeleteMapping("/delete-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> deleteRole(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long id) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
        roleService.deleteRole(id);
        
        return ResponseEntity.ok(new ApiResponse<RoleVO>("SUCCESS", "Successfully deleted the role with Id: "));
    }
}
