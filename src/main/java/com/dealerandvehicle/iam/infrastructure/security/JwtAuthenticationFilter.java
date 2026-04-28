package com.dealerandvehicle.iam.infrastructure.security;

import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtTokenService;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Populates the security context from a Bearer JWT. Invalid or missing tokens leave the
 * context unauthenticated; secured endpoints are rejected by the authorization filter.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String BEARER = "Bearer ";

	private final JwtTokenService jwtTokenService;

	public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
		this.jwtTokenService = jwtTokenService;
	}

	@Override
	protected void doFilterInternal(
			@NonNull HttpServletRequest request,
			@NonNull HttpServletResponse response,
			@NonNull FilterChain filterChain) throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (StringUtils.hasText(header) && header.startsWith(BEARER)) {
			String token = header.substring(BEARER.length());
			jwtTokenService
					.parseAndValidate(token)
					.ifPresent(this::setAuthentication);
		}
		filterChain.doFilter(request, response);
	}

	private void setAuthentication(JwtUserPrincipal principal) {
		var token = new UsernamePasswordAuthenticationToken(
				principal,
				null,
				List.of(new SimpleGrantedAuthority("ROLE_" + principal.role().name())));
		SecurityContextHolder.getContext().setAuthentication(token);
	}
}
