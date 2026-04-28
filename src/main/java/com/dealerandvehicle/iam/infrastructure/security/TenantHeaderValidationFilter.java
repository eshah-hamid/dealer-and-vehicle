package com.dealerandvehicle.iam.infrastructure.security;

import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.ApiRoutes;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * For scoped API routes, ensures {@code X-Tenant-Id} matches the {@code tenant_id} claim in the JWT.
 * {@link Role#GLOBAL_ADMIN} skips this check. Missing header → {@code 400}; JWT mismatch → {@code 403}.
 */
public class TenantHeaderValidationFilter extends OncePerRequestFilter {

	public static final String X_TENANT_ID = "X-Tenant-Id";

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		if (!isTenantScopedRequest(request)) {
			filterChain.doFilter(request, response);
			return;
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null
				|| !auth.isAuthenticated()
				|| !(auth.getPrincipal() instanceof JwtUserPrincipal principal)) {
			filterChain.doFilter(request, response);
			return;
		}
		if (principal.role() == Role.GLOBAL_ADMIN) {
			filterChain.doFilter(request, response);
			return;
		}
		String header = request.getHeader(X_TENANT_ID);
		if (!StringUtils.hasText(header)) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing X-Tenant-Id header");
			return;
		}
		UUID headerTenant;
		try {
			headerTenant = UUID.fromString(header.trim());
		} catch (IllegalArgumentException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid X-Tenant-Id");
			return;
		}
		UUID tokenTenant = principal.tenantId();
		if (tokenTenant == null || !tokenTenant.equals(headerTenant)) {
			response.sendError(
					HttpServletResponse.SC_FORBIDDEN,
					"Cross-tenant access blocked");
			return;
		}
		filterChain.doFilter(request, response);
	}

	/**
	 * Applies only under {@link ApiRoutes#API_V1} except auth routes, H2 console, and URIs outside
	 * {@value ApiRoutes#API_V1}.
	 */
	private boolean isTenantScopedRequest(HttpServletRequest request) {
		String p = ApiRoutes.relativePath(request);
		if (p.contains("/h2-console")) {
			return false;
		}
		if (!p.startsWith(ApiRoutes.API_V1)) {
			return false;
		}
		/** Login stays public w.r.t. {@code X-Tenant-Id}; register is tenant-aligned for tenant users. */
		if (p.startsWith(ApiRoutes.API_V1 + "/auth/login")) {
			return false;
		}
		return true;
	}
}
