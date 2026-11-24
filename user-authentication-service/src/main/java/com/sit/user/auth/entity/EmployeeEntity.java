package com.sit.user.auth.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "EMPLOYEES")
public class EmployeeEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "EMPLOYEE_ID")
	private Long id;
	
	@Column(name = "NAME", nullable = false, length = 100)
	private String name;
	
//	@Column(name = "EMAIL", nullable = false, unique = true, length = 250)
//	private String email;
//	
//	@Column(name = "PASSWORD", nullable = false, length = 150)
//	private String password;
	
	@Column(name = "DEPARTMENT", nullable = false, length = 50)
	private String department;
	
	@Column(name = "PROJECT", nullable = true, length = 250)
	private String project;
	
	@Column(name = "MANAGER_ID", nullable = true)
	private Long managerId;
	
//	@ManyToMany(fetch = FetchType.LAZY)
//    @JoinTable(
//        name = "employee_roles",
//        joinColumns = @JoinColumn(name = "employee_id"),
//        inverseJoinColumns = @JoinColumn(name = "role_id")
//    )
//    private Set<RoleEntity> roles = new HashSet<>();

	public EmployeeEntity() {}

	public EmployeeEntity(Long id, String name, String department, String project,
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

//	public Set<RoleEntity> getRoles() {
//		return roles;
//	}
//
//	public void setRoles(Set<RoleEntity> roles) {
//		this.roles = roles;
//	}
//	
//    // Helper methods to keep both sides of the relationship in sync
//    public void addRole(RoleEntity role) {
//        this.roles.add(role);
//        role.getEmployees().add(this);
//    }
//
//    public void removeRole(RoleEntity role) {
//        this.roles.remove(role);
//        role.getEmployees().remove(this);
//    }

	@Override
	public String toString() {
		return "EmployeeEntity [id=" + id + ", name=" + name + ", department=" + department + ", project=" + project + ", managerId=" + managerId + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EmployeeEntity other = (EmployeeEntity) obj;
		return Objects.equals(id, other.id);
	}

//	@Override
//	public int hashCode() {
//		return Objects.hash(email);
//	}
//
//	@Override
//	public boolean equals(Object obj) {
//		if (this == obj)
//			return true;
//		
//		if (obj == null)
//			return false;
//		
//		if (getClass() != obj.getClass())
//			return false;
//		
//		EmployeeEntity other = (EmployeeEntity) obj;
//		
//		return Objects.equals(email, other.email);
//	}
	
}
