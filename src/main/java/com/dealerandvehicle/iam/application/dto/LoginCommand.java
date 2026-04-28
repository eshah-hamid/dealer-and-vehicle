package com.dealerandvehicle.iam.application.dto;

public record LoginCommand(
		String username,
		String password) {
}
