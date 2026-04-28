package com.dealerandvehicle.iam.web.controller;

import com.dealerandvehicle.iam.application.service.DealerService;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.ApiRoutes;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

/**
 * Admin-only dealer operations. Base path: {@value ApiRoutes#API_V1}{@code /admin/dealers}.
 */
@RestController
@RequestMapping(ApiRoutes.API_V1 + "/admin/dealers")
public class AdminDealerController {

	private final DealerService dealerService;

	public AdminDealerController(DealerService dealerService) {
		this.dealerService = dealerService;
	}

	/**
	 * Counts dealers grouped by subscription type.
	 *
	 * <p><strong>Scope:</strong></p>
	 * <ul>
	 *   <li>No {@code tenantId} query parameter — counts are <strong>platform-wide</strong> (all tenants).</li>
	 *   <li>{@code tenantId} present — counts are <strong>only for that tenant</strong>.</li>
	 * </ul>
	 *
	 * <p>Response always includes both {@link SubscriptionType} keys with non-negative counts, e.g.
	 * {@code {"BASIC": n, "PREMIUM": m}}.</p>
	 *
	 * <p><strong>Authorization:</strong> {@link Role#GLOBAL_ADMIN} only.</p>
	 */
	@GetMapping("/countBySubscription")
	public Map<SubscriptionType, Long> countBySubscription(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@RequestParam(required = false) UUID tenantId) {
		requireGlobalAdmin(principal);
		return dealerService.countDealersBySubscription(tenantId);
	}

	private static void requireGlobalAdmin(JwtUserPrincipal principal) {
		if (principal == null || principal.role() != Role.GLOBAL_ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "GLOBAL_ADMIN role required");
		}
	}
}
