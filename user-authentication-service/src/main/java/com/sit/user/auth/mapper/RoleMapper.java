package com.sit.user.auth.mapper;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.sit.common.models.RoleVO;
import com.sit.user.auth.entity.RoleEntity;

@Component
public class RoleMapper {
	
	public RoleVO mapEntityToVO(RoleEntity roleEntity) {
		if(roleEntity == null) {
			return null;
		}
		
		RoleVO roleVO = new RoleVO(roleEntity.getId(), roleEntity.getRoleName(), null);
		
		return roleVO;
	}
	
	public RoleEntity mapVoToEntity(RoleVO roleVO) {
		if(roleVO == null) {
			return null;
		}
		
		RoleEntity roleEntity = new RoleEntity(roleVO.getId(), roleVO.getRoleName(), null);
		
		return roleEntity;
	}
	
	public RoleEntity updateExistingRoleEntity(RoleVO roleVO, RoleEntity roleEntity) {
		if(roleVO == null) {
			return roleEntity;
		}
		
		roleEntity = new RoleEntity(roleVO.getId(), roleVO.getRoleName(), null);
		
		return roleEntity;
	}
	
	public Set<RoleVO> mapEntitiesToVOs(Set<RoleEntity> roleEntities) {
		if(roleEntities == null || roleEntities.isEmpty()) {
			return null;
		}
		
		Set<RoleVO> roleVoList = new HashSet<>(roleEntities.size());
		for(RoleEntity roleEntity : roleEntities) {
			roleVoList.add(mapEntityToVO(roleEntity));
		}
		
		return roleVoList;
	}
	
	public Set<RoleEntity> mapVOsToEntities(Set<RoleVO> roleVOs) {
		if(roleVOs == null || roleVOs.isEmpty()) {
			return null;
		}
		
		Set<RoleEntity> roleEntities = new HashSet<>(roleVOs.size());
		for(RoleVO roleVO : roleVOs) {
			roleEntities.add(mapVoToEntity(roleVO));
		}
		
		return roleEntities;
	}
	
	public String normalizeRoleName(String name) {
        if (name == null) {
            return null;
        }
        String formatted = name.trim().toUpperCase();
        return formatted.startsWith("ROLE_") ? formatted : "ROLE_" + formatted;
    }

}
