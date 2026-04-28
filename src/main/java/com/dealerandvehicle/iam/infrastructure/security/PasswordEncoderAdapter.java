package com.dealerandvehicle.iam.infrastructure.security;

import com.dealerandvehicle.iam.application.port.PasswordEncoderPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordEncoderAdapter implements PasswordEncoderPort {

	private final PasswordEncoder delegate;

	public PasswordEncoderAdapter(PasswordEncoder delegate) {
		this.delegate = delegate;
	}

	@Override
	public String encode(String rawPassword) {
		return delegate.encode(rawPassword);
	}

	@Override
	public boolean matches(String rawPassword, String encodedPassword) {
		return delegate.matches(rawPassword, encodedPassword);
	}
}
