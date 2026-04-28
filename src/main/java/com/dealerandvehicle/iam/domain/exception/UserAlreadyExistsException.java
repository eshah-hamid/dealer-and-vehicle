package com.dealerandvehicle.iam.domain.exception;

public class UserAlreadyExistsException extends DomainException {

	public UserAlreadyExistsException(String username) {
		super("User already exists: " + username);
	}
}
