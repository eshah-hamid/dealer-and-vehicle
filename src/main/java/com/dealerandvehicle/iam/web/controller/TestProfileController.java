package com.dealerandvehicle.iam.web.controller;

import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.dto.ProfileResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.dealerandvehicle.iam.web.ApiRoutes;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiRoutes.API_V1 + "/test")
public class TestProfileController {

	@GetMapping("/profile")
	public ProfileResponse profile(@AuthenticationPrincipal JwtUserPrincipal principal) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		return new ProfileResponse(principal.username(), principal.role(), principal.tenantId());
	}
}
