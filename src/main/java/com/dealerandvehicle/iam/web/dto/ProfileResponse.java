package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.Role;

import java.util.UUID;

public record ProfileResponse(
		String username,
		Role role,
		UUID tenantId) {
}
