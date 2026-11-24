package com.sit.common.models;

public class EmployeeVO implements Comparable<EmployeeVO> {
	
	private Long id;
	private String name;
//	private String email;
//	private String password;
	private String department;
	private String project;
	private Long managerId;
//    private Set<RoleVO> roles = new HashSet<>();

	public EmployeeVO() {}

	public EmployeeVO(Long id, String name, String department, String project,
			Long managerId) {
		this.id = id;
		this.name = name;
//		this.email = email;
//		this.password = password;
		this.department = department;
		this.project = project;
		this.managerId = managerId;
//		this.roles = roles;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

//	public String getEmail() {
//		return email;
//	}
//
//	public void setEmail(String email) {
//		this.email = email;
//	}
//
//	public String getPassword() {
//		return password;
//	}
//
//	public void setPassword(String password) {
//		this.password = password;
//	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getProject() {
		return project;
	}

	public void setProject(String project) {
		this.project = project;
	}

	public Long getManagerId() {
		return managerId;
	}

	public void setManagerId(Long managerId) {
		this.managerId = managerId;
	}

//	public Set<RoleVO> getRoles() {
//		return roles;
//	}
//
//	public void setRoles(Set<RoleVO> roles) {
//		this.roles = roles;
//	}

	@Override
	public String toString() {
		return "EmployeeVO [id=" + id + ", name=" + name + ", department=" + department + ", project=" + project + ", managerId=" + managerId + "]";
	}

	@Override
	public int compareTo(EmployeeVO empVO) {
		if(empVO == null) {
			return 0;
		}
		
		return name.compareTo(empVO.getName());
	}
	
}
