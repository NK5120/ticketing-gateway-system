package com.sit.user.auth.mapper;

import org.springframework.stereotype.Component;

import com.sit.common.models.EmployeeLoginVO;
import com.sit.user.auth.entity.EmployeeLoginEntity;
import com.sit.user.auth.entity.RoleEntity;

import java.util.stream.Collectors;

@Component
public class EmployeeLoginMapper {

    public EmployeeLoginVO mapEntityToVo(EmployeeLoginEntity entity) {
        if (entity == null) {
            return null;
        }

        EmployeeLoginVO vo = new EmployeeLoginVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeEntity() != null ? entity.getEmployeeEntity().getId() : null);
        vo.setUsername(entity.getUsername());
        vo.setEmail(entity.getEmail());
        vo.setEnabled(entity.isEnabled());
        vo.setAccountNonLocked(entity.isAccountNonLocked());
        vo.setMustChangePassword(entity.isMustChangePassword());
        vo.setFailedLoginAttempts(entity.getFailedLoginAttempts());
        vo.setLockTime(entity.getLockTime());
        vo.setPasswordChangedAt(entity.getPasswordChangedAt());
        vo.setLastLoginAt(entity.getLastLoginAt());
        vo.setLastLoginIp(entity.getLastLoginIp());
        vo.setCreatedAt(entity.getCreatedAt());

        if (entity.getRoles() != null) {
            vo.setRoles(entity.getRoles().stream()
                    .map(RoleEntity::getRoleName)
                    .map(roleEnum -> roleEnum.getDisplayName())
                    .collect(Collectors.toSet()));
        }

        return vo;
    }
}
