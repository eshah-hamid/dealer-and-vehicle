package com.dealerandvehicle.iam.domain.exception;

public class PasswordMismatchException extends DomainException {

	public PasswordMismatchException() {
		super("Password and confirm password do not match");
	}
}
