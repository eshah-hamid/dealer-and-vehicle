package com.dealerandvehicle.iam.infrastructure.security.jwt;

import com.dealerandvehicle.iam.domain.model.Role;

import java.util.UUID;

/**
 * Principal stored in {@link org.springframework.security.core.context.SecurityContext} after JWT validation.
 */
public record JwtUserPrincipal(
		String username,
		Role role,
		UUID tenantId) {
}
