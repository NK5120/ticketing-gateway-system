package com.sit.common.models;

import java.util.Set;

import com.sit.common.lib.enums.RoleEnum;

public class RoleVO implements Comparable<RoleVO> {
	
	private Long id;
	private RoleEnum roleName;
    private Set<EmployeeLoginVO> employeeLogins;

	public RoleVO() {}

	public RoleVO(Long id, RoleEnum roleName, Set<EmployeeLoginVO> employeeLogins) {
		this.id = id;
		this.roleName = roleName;
		this.employeeLogins = employeeLogins;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public RoleEnum getRoleName() {
		return roleName;
	}

	public void setRoleName(RoleEnum roleName) {
		this.roleName = roleName;
	}

	public Set<EmployeeLoginVO> getEmployeeLogins() {
		return employeeLogins;
	}

	public void setEmployeeLogins(Set<EmployeeLoginVO> employeeLogins) {
		this.employeeLogins = employeeLogins;
	}

	@Override
	public String toString() {
		return "RoleVO [id=" + id + ", name=" + roleName + ", employees=" + employeeLogins + "]";
	}

	@Override
	public int compareTo(RoleVO roleVO) {
		if(roleVO == null) {
			return 0;
		}
		
		
		return this.roleName.compareTo(roleVO.getRoleName());
	}
	
}
