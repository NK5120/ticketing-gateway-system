package com.sit.user.auth.mapper;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.sit.common.models.EmployeeVO;
import com.sit.user.auth.entity.EmployeeEntity;

@Component
public class EmployeeMapper {
	
    /**
     * Converts an Employee JPA entity into an EmployeeVO response object.
     */
    public EmployeeVO mapEntityToVo(EmployeeEntity entity) {
        if (entity == null) {
            return null;
        }
        
        EmployeeVO employeeVO = new EmployeeVO(
        		entity.getId(), entity.getName(), entity.getDepartment(), entity.getProject(),
        		entity.getManagerId());

        return employeeVO;
    }
	
    /**
     * Converts an EmployeeVO request object to Employee JPA entity.
     */
    public EmployeeEntity mapVoToEntity(EmployeeVO employeeVO) {
        if (employeeVO == null) {
            return null;
        }
        
        EmployeeEntity employeeEntity = new EmployeeEntity(
        		employeeVO.getId(), employeeVO.getName(), employeeVO.getDepartment(), employeeVO.getProject(),
        		employeeVO.getManagerId());

        return employeeEntity;
    }
	
    /**
     * Update an Employee JPA entity with data from EmployeeVO request object.
     */
    public EmployeeEntity updateExistingEmployeeEntity(EmployeeVO employeeVO, EmployeeEntity entity) {
        if (employeeVO == null) {
            return entity;
        }
        
        EmployeeEntity employeeEntity = new EmployeeEntity(
        		entity.getId(), entity.getName(), entity.getDepartment(), entity.getProject(),
        		entity.getManagerId());

        return employeeEntity;
    }
    
    public Set<EmployeeVO> mapEntitiesToVOs(Set<EmployeeEntity> entities) {
        if (entities == null) {
            return null;
        }
        
        Set<EmployeeVO> employeeVOs = new HashSet<>(entities.size());
        for(EmployeeEntity employeeEntity : entities) {
        	employeeVOs.add(mapEntityToVo(employeeEntity));
        }

        return employeeVOs;
    }
    
    public Set<EmployeeEntity> mapVOsEntities(Set<EmployeeVO> employees) {
        if (employees == null) {
            return null;
        }
        
        Set<EmployeeEntity> employeeEntities = new HashSet<>(employees.size());
        for(EmployeeVO employeeVO : employees) {
        	employeeEntities.add(mapVoToEntity(employeeVO));
        }

        return employeeEntities;
    }
    
}

