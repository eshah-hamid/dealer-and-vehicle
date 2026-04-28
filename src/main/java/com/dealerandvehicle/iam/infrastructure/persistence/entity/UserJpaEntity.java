package com.dealerandvehicle.iam.infrastructure.persistence.entity;

import com.dealerandvehicle.iam.domain.model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(
		name = "users",
		uniqueConstraints = @UniqueConstraint(name = "uk_users_username", columnNames = "username"))
public class UserJpaEntity {

	@Id
	private UUID id;

	@Column(nullable = false, length = 64, unique = true)
	private String username;

	@Column(name = "password_hash", nullable = false, length = 255)
	private String passwordHash;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	@JoinColumn(name = "tenant_id", nullable = true)
	private TenantJpaEntity tenant;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private Role role;

	protected UserJpaEntity() {
	}

	public UserJpaEntity(UUID id, String username, String passwordHash, TenantJpaEntity tenant, Role role) {
		this.id = id;
		this.username = username;
		this.passwordHash = passwordHash;
		this.tenant = tenant;
		this.role = role;
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public TenantJpaEntity getTenant() {
		return tenant;
	}

	public void setTenant(TenantJpaEntity tenant) {
		this.tenant = tenant;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}
}
