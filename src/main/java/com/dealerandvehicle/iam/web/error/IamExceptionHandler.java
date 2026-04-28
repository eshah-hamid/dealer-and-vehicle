package com.dealerandvehicle.iam.web.error;

import com.dealerandvehicle.iam.domain.exception.DomainException;
import com.dealerandvehicle.iam.domain.exception.InvalidCredentialsException;
import com.dealerandvehicle.iam.domain.exception.PasswordMismatchException;
import com.dealerandvehicle.iam.domain.exception.RegistrationNotAllowedException;
import com.dealerandvehicle.iam.domain.exception.UserAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.net.URI;
import java.util.stream.Collectors;

@RestControllerAdvice
public class IamExceptionHandler {

	@ExceptionHandler(InvalidCredentialsException.class)
	public ProblemDetail handleInvalid(InvalidCredentialsException ex, WebRequest request) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNAUTHORIZED, ex.getMessage());
		pd.setType(URI.create("urn:iam:invalid-credentials"));
		pd.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));
		return pd;
	}

	@ExceptionHandler(UserAlreadyExistsException.class)
	public ProblemDetail handleExists(UserAlreadyExistsException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		pd.setType(URI.create("urn:iam:user-exists"));
		return pd;
	}

	@ExceptionHandler(RegistrationNotAllowedException.class)
	public ProblemDetail handleRegistration(RegistrationNotAllowedException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		pd.setType(URI.create("urn:iam:bad-registration"));
		return pd;
	}

	@ExceptionHandler(PasswordMismatchException.class)
	public ProblemDetail handlePasswordMismatch(PasswordMismatchException ex) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		pd.setType(URI.create("urn:iam:password-mismatch"));
		return pd;
	}

	@ExceptionHandler(DomainException.class)
	public ProblemDetail handleDomain(DomainException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail handleIntegrity(DataIntegrityViolationException ex, WebRequest request) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				"A database constraint prevented this operation (duplicate value or referenced row).");
		pd.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));
		return pd;
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ProblemDetail handleBadArg(IllegalArgumentException ex, WebRequest request) {
		ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
		pd.setInstance(URI.create(request.getDescription(false).replace("uri=", "")));
		return pd;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
		String msg = ex.getBindingResult().getFieldErrors().stream()
				.map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
	}
}
