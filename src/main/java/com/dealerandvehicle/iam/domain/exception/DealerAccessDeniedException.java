package com.dealerandvehicle.iam.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class DealerAccessDeniedException extends RuntimeException {

	public DealerAccessDeniedException() {
		super("Cross-tenant access blocked");
	}
}
