package com.dealerandvehicle.iam.domain.exception;

public class InvalidCredentialsException extends DomainException {

	public InvalidCredentialsException() {
		super("Invalid username or password");
	}
}
