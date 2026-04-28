package com.dealerandvehicle.iam.domain.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class User {

	private final UUID id;
	private final String username;
	private final String passwordHash;
	private final UUID tenantId;
	private final Role role;

	public User(UUID id, String username, String passwordHash, UUID tenantId, Role role) {
		this.id = id;
		this.username = username;
		this.passwordHash = passwordHash;
		this.tenantId = tenantId;
		this.role = role;
	}

	public UUID getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public Optional<UUID> getTenantId() {
		return Optional.ofNullable(tenantId);
	}

	public Role getRole() {
		return role;
	}

	public boolean isGlobalAdmin() {
		return role == Role.GLOBAL_ADMIN;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		User user = (User) o;
		return Objects.equals(id, user.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
