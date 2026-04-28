package com.dealerandvehicle.iam.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "iam.jwt")
public class JwtProperties {

	/**
	 * HMAC key material (UTF-8); use at least 32 bytes in production.
	 */
	private String secret = "dev-secret-must-be-at-least-32-chars!!";

	/**
	 * Access token time-to-live in milliseconds.
	 */
	private long expirationMs = 86_400_000L;

	public String getSecret() {
		return secret;
	}

	public void setSecret(String secret) {
		this.secret = secret;
	}

	public long getExpirationMs() {
		return expirationMs;
	}

	public void setExpirationMs(long expirationMs) {
		this.expirationMs = expirationMs;
	}
}
