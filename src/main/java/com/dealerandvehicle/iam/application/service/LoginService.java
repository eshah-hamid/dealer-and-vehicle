package com.dealerandvehicle.iam.application.service;

import com.dealerandvehicle.iam.application.dto.AuthResultDto;
import com.dealerandvehicle.iam.application.dto.LoginCommand;
import com.dealerandvehicle.iam.application.port.PasswordEncoderPort;
import com.dealerandvehicle.iam.application.port.TokenServicePort;
import com.dealerandvehicle.iam.application.port.UserRepositoryPort;
import com.dealerandvehicle.iam.domain.exception.InvalidCredentialsException;
import com.dealerandvehicle.iam.domain.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

	private final UserRepositoryPort userRepository;
	private final PasswordEncoderPort passwordEncoder;
	private final TokenServicePort tokenService;

	public LoginService(
			UserRepositoryPort userRepository,
			PasswordEncoderPort passwordEncoder,
			TokenServicePort tokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	@Transactional(readOnly = true)
	public AuthResultDto login(LoginCommand command) {
		User user = userRepository
				.findByUsername(command.username())
				.orElseThrow(InvalidCredentialsException::new);
		if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
			throw new InvalidCredentialsException();
		}
		return new AuthResultDto(tokenService.createAccessToken(user));
	}
}
