package com.sit.user.auth.entity;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.sit.common.lib.enums.RoleEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "ROLES")
public class RoleEntity {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ROLE_ID")
    private Long id;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "ROLE_NAME", nullable = false, unique = true, length = 50)
	private RoleEnum roleName = RoleEnum.USER;

	@ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<EmployeeLoginEntity> employeeLogins = new HashSet<>();

	public RoleEntity() {}

	public RoleEntity(Long id, RoleEnum roleName, Set<EmployeeLoginEntity> employeeLogins) {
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

	public void setName(RoleEnum roleName) {
		this.roleName = roleName;
	}

	public Set<EmployeeLoginEntity> getEmployeeLogins() {
		return employeeLogins;
	}

	public void setEmployeeLogins(Set<EmployeeLoginEntity> employeeLogins) {
		this.employeeLogins = employeeLogins;
	}

	@Override
	public String toString() {
		return "RoleEntity [id=" + id + ", name=" + roleName + ", employee logins=" + employeeLogins + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(roleName);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		
		if (obj == null)
			return false;
		
		if (getClass() != obj.getClass())
			return false;
		
		RoleEntity other = (RoleEntity) obj;
		
		return Objects.equals(roleName, other.roleName);
	}
	
	
}
