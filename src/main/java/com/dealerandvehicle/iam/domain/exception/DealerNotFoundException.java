package com.dealerandvehicle.iam.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DealerNotFoundException extends RuntimeException {

	public DealerNotFoundException() {
		super("Dealer not found");
	}
}
