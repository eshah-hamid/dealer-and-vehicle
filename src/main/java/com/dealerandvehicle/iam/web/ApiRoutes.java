package com.dealerandvehicle.iam.web;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Base path prefix for REST controllers ({@value #API_V1}).
 */
public final class ApiRoutes {

	public static final String API_V1 = "/api/v1";

	private ApiRoutes() {
	}

	/** Relative path below context root (handles {@code servletContext.path} correctly). */
	public static String relativePath(HttpServletRequest request) {
		String uri = request.getRequestURI();
		if (uri == null) {
			return "";
		}
		String ctx = request.getContextPath();
		if (ctx == null || ctx.isEmpty()) {
			return uri;
		}
		return uri.startsWith(ctx) ? uri.substring(ctx.length()) : uri;
	}
}
