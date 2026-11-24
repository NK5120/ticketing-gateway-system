package com.sit.user.auth.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
    public ResponseEntity<ApiResponse<RoleVO>> createRole(@Valid @RequestBody RoleVO roleVO) {
        RoleVO created = roleService.addRole(roleVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<>("SUCCESS", "Role created successfully.", created));
    }

    @GetMapping("/view-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> getRoleById(@PathVariable Long id) {
    	RoleVO roleVO = roleService.getRoleById(id);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Found role with id: " + roleVO.getId(), roleVO));
    }

    @GetMapping("/view-roles")
    public ResponseEntity<ApiResponse<RoleVO>> getAllRoles() {
    	Set<RoleVO> roles = roleService.getAllRoles();
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Found roles.", new ArrayList<>(roles)));
    }

    @PutMapping("/update-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleVO roleVO) {
        if (roleVO.getId() != null && !id.equals(roleVO.getId())) {
            throw new BadRequestException("Path ID (" + id + ") does not match request body ID (" + roleVO.getId() + ").");
        }
        
        RoleVO updatedRoleVO = roleService.updateRole(id, roleVO);

        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Updated role successfully.", updatedRoleVO));
    }

    @DeleteMapping("/delete-role/{id}")
    public ResponseEntity<ApiResponse<RoleVO>> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Successfully deleted the role with Id: ", null));
    }
}
