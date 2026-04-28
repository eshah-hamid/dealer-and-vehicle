package com.dealerandvehicle.iam.web.controller;

import com.dealerandvehicle.iam.application.dto.AuthResultDto;
import com.dealerandvehicle.iam.application.dto.LoginCommand;
import com.dealerandvehicle.iam.application.dto.RegisterUserCommand;
import com.dealerandvehicle.iam.application.service.LoginService;
import com.dealerandvehicle.iam.application.service.RegisterUserService;
import com.dealerandvehicle.iam.domain.exception.PasswordMismatchException;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.dto.LoginRequest;
import com.dealerandvehicle.iam.web.dto.RegisterRequest;
import com.dealerandvehicle.iam.web.dto.TokenResponse;
import jakarta.validation.Valid;
import com.dealerandvehicle.iam.web.ApiRoutes;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(ApiRoutes.API_V1 + "/auth")
public class AuthController {

	private final RegisterUserService registerUserService;
	private final LoginService loginService;

	public AuthController(RegisterUserService registerUserService, LoginService loginService) {
		this.registerUserService = registerUserService;
		this.loginService = loginService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public TokenResponse register(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@Valid @RequestBody RegisterRequest request) {
		if (principal == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}
		if (!request.password().equals(request.confirmPassword())) {
			throw new PasswordMismatchException();
		}
		RegisterUserCommand command =
				new RegisterUserCommand(
						request.username(), request.password(), request.role(), request.tenantName());
		AuthResultDto result =
				registerUserService.register(command, principal.role(), principal.tenantId());
		return new TokenResponse(result.accessToken());
	}

	@PostMapping("/login")
	public TokenResponse login(@Valid @RequestBody LoginRequest request) {
		AuthResultDto result = loginService.login(new LoginCommand(request.username(), request.password()));
		return new TokenResponse(result.accessToken());
	}
}
