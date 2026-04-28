package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.Role;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
		@NotBlank String username,
		@NotBlank String password,
		@NotBlank String confirmPassword,
		Role role,
		/**
		 * Required when a global admin creates TENANT_ADMIN/TENANT_USER (must match a tenant name in the
		 * database). Ignored for tenant admins/users — the new user is created in the caller's tenant.
		 */
		String tenantName) {
	public RegisterRequest {
		if (role == null) {
			role = Role.TENANT_USER;
		}
	}
}
