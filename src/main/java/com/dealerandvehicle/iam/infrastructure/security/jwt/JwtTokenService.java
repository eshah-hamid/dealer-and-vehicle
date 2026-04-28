package com.dealerandvehicle.iam.infrastructure.security.jwt;

import com.dealerandvehicle.iam.application.port.TokenServicePort;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.User;
import com.dealerandvehicle.iam.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtTokenService implements TokenServicePort {

	public static final String CLAIM_ROLE = "role";
	public static final String CLAIM_TENANT_ID = "tenant_id";

	private final JwtProperties jwtProperties;
	private final SecretKey signingKey;

	public JwtTokenService(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
		this.signingKey = buildKey(jwtProperties.getSecret());
	}

	private static SecretKey buildKey(String secret) {
		byte[] keyBytes;
		if (isLikelyBase64(secret)) {
			try {
				keyBytes = Decoders.BASE64.decode(secret);
			} catch (Exception e) {
				keyBytes = secret.getBytes();
			}
		} else {
			keyBytes = secret.getBytes();
		}
		return Keys.hmacShaKeyFor(keyBytes);
	}

	private static boolean isLikelyBase64(String s) {
		if (s == null || s.length() < 32) {
			return false;
		}
		return s.chars()
				.filter(c -> c != '\n' && c != '\r' && c != '=')
				.allMatch(c -> (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '+' || c == '/');
	}

	@Override
	public String createAccessToken(User user) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());
		var builder = Jwts.builder()
				.subject(user.getUsername())
				.issuedAt(now)
				.expiration(expiry)
				.claim(CLAIM_ROLE, user.getRole().name());
		user.getTenantId().ifPresent(
				tid -> builder.claim(CLAIM_TENANT_ID, tid.toString()));
		return builder.signWith(signingKey).compact();
	}

	public Optional<JwtUserPrincipal> parseAndValidate(String token) {
		try {
			Claims claims = Jwts.parser()
					.verifyWith(signingKey)
					.build()
					.parseSignedClaims(token)
					.getPayload();
			String username = claims.getSubject();
			Role role = Role.valueOf(claims.get(CLAIM_ROLE, String.class));
			UUID tenantId = null;
			Object rawTenant = claims.get(CLAIM_TENANT_ID);
			if (rawTenant != null) {
				tenantId = UUID.fromString(rawTenant.toString());
			}
			return Optional.of(new JwtUserPrincipal(username, role, tenantId));
		} catch (Exception e) {
			return Optional.empty();
		}
	}
}
