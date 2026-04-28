package com.dealerandvehicle.iam.web.controller;

import com.dealerandvehicle.iam.application.service.VehicleService;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.VehicleJpaEntity;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.ApiRoutes;
import com.dealerandvehicle.iam.web.dto.CreateVehicleRequest;
import com.dealerandvehicle.iam.web.dto.PagedDto;
import com.dealerandvehicle.iam.web.dto.PatchVehicleRequest;
import com.dealerandvehicle.iam.web.dto.VehicleResponse;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiRoutes.API_V1 + "/vehicles")
public class VehicleController {

	private final VehicleService vehicleService;

	public VehicleController(VehicleService vehicleService) {
		this.vehicleService = vehicleService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VehicleResponse create(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@Valid @RequestBody CreateVehicleRequest request) {
		requireAuth(principal);
		TenantJpaEntity tenant = vehicleService.resolveTenantForMutation(principal, request.tenantId());
		VehicleJpaEntity saved =
				vehicleService.create(tenant, request.dealerId(), request.model(), request.price(), request.status());
		return VehicleResponse.fromEntity(saved);
	}

	@GetMapping("/{id}")
	public VehicleResponse getById(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
		requireAuth(principal);
		VehicleJpaEntity e = vehicleService.getById(principal, id);
		return VehicleResponse.fromEntity(e);
	}

	@GetMapping
	public PagedDto<VehicleResponse> list(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@RequestParam(required = false) UUID tenantId,
			@RequestParam(required = false) String model,
			@RequestParam(required = false) VehicleStatus status,
			@RequestParam(required = false) BigDecimal priceMin,
			@RequestParam(required = false) BigDecimal priceMax,
			@RequestParam(required = false) SubscriptionType subscription,
			@PageableDefault(size = 20, sort = "model") Pageable pageable) {
		requireAuth(principal);
		UUID listTenantId = vehicleService.resolveListTenant(principal, tenantId);
		return PagedDto.from(
				vehicleService
						.findFiltered(
								listTenantId, model, status, priceMin, priceMax, subscription, pageable)
						.map(VehicleResponse::fromEntity));
	}

	@PatchMapping("/{id}")
	public VehicleResponse patch(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@PathVariable UUID id,
			@RequestBody PatchVehicleRequest request) {
		requireAuth(principal);
		VehicleJpaEntity updated =
				vehicleService.patch(principal, id, request.model(), request.price(), request.status(), request.dealerId());
		return VehicleResponse.fromEntity(updated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
		requireAuth(principal);
		vehicleService.delete(principal, id);
	}

	private static void requireAuth(JwtUserPrincipal principal) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
	}
}
