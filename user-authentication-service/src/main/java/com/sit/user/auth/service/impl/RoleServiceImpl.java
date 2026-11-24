package com.sit.user.auth.service.impl;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sit.common.lib.enums.RoleEnum;
import com.sit.common.models.RoleVO;
import com.sit.user.auth.entity.RoleEntity;
import com.sit.user.auth.exception.BadRequestException;
import com.sit.user.auth.exception.DuplicateResourceException;
import com.sit.user.auth.exception.ResourceNotFoundException;
import com.sit.user.auth.mapper.RoleMapper;
import com.sit.user.auth.repos.RoleRepository;
import com.sit.user.auth.service.RoleService;

@Service
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {
	
	private RoleRepository roleRepository;
	private RoleMapper roleMapper;
	
	public RoleServiceImpl(RoleRepository roleRepository, RoleMapper roleMapper) {
		this.roleRepository = roleRepository;
		this.roleMapper = roleMapper;
	}

	@Override
    @Transactional
    public RoleVO addRole(RoleVO roleVO) {
		RoleEnum roleEnum = roleVO.getRoleName();
	    if (roleEnum == null) {
	        throw new IllegalArgumentException("Role name is required");
	    }

        if (roleRepository.existsByRoleName(roleEnum)) {
            throw new DuplicateResourceException("Role already exists with name: " + roleEnum.name());
        }

        RoleEntity newRole = roleMapper.mapVoToEntity(roleVO);
        RoleEntity savedRole = roleRepository.save(newRole);
        return roleMapper.mapEntityToVO(savedRole);
    }

    @Override
    public RoleVO getRoleById(Long id) {
        RoleEntity role = findRoleOrThrow(id);
        return roleMapper.mapEntityToVO(role);
    }

    @Override
    public Set<RoleVO> getAllRoles() {
        return roleRepository.findAll()
                .stream()
                .map(roleMapper::mapEntityToVO)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public RoleVO updateRole(Long roleId, RoleVO roleVO) {
        if (roleId == null) {
            throw new BadRequestException("Role ID is required for update.");
        }
        
        
        if (roleVO.getRoleName() == null) {
            throw new IllegalArgumentException("Role name is required");
        }

        RoleEntity existingRole = findRoleOrThrow(roleId);

        // Check uniqueness only if the role name has changed
        if (!existingRole.getRoleName().getAuthority().equalsIgnoreCase(roleVO.getRoleName().getAuthority())
                && roleRepository.existsByRoleName(roleVO.getRoleName())) {
            throw new DuplicateResourceException("Role name already in use: " + roleVO.getRoleName().name());
        }

        roleMapper.updateExistingRoleEntity(roleVO, existingRole);
        RoleEntity updatedRole = roleRepository.save(existingRole);
        
        return roleMapper.mapEntityToVO(updatedRole);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        RoleEntity role = findRoleOrThrow(id);

        // Prevent deleting a role that is actively assigned to employees
        if (role.getEmployeeLogins() != null && !role.getEmployeeLogins().isEmpty()) {
            throw new BadRequestException(
                    "Cannot delete role '" + role.getRoleName().getAuthority() + "' because it is currently assigned to "
                            + role.getEmployeeLogins().size() + " employee(s)."
            );
        }

        roleRepository.delete(role);
    }

    // --- Private Helper Methods ---

    private RoleEntity findRoleOrThrow(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + id));
    }

}
