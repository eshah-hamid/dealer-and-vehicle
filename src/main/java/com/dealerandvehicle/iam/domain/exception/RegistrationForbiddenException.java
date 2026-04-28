package com.dealerandvehicle.iam.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class RegistrationForbiddenException extends RuntimeException {

	public RegistrationForbiddenException(String message) {
		super(message);
	}
}
