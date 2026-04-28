package com.dealerandvehicle.iam.application.dto;

import com.dealerandvehicle.iam.domain.model.Role;

public record RegisterUserCommand(
		String username,
		String password,
		Role role,
		String tenantName) {
}
