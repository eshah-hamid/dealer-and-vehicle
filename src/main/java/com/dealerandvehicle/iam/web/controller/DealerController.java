package com.dealerandvehicle.iam.web.controller;

import com.dealerandvehicle.iam.application.service.DealerService;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.DealerJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import com.dealerandvehicle.iam.web.dto.CreateDealerRequest;
import com.dealerandvehicle.iam.web.dto.DealerResponse;
import com.dealerandvehicle.iam.web.dto.PagedDto;
import com.dealerandvehicle.iam.web.dto.PatchDealerRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.dealerandvehicle.iam.web.ApiRoutes;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.API_V1 + "/dealers")
public class DealerController {

	private final DealerService dealerService;

	public DealerController(DealerService dealerService) {
		this.dealerService = dealerService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DealerResponse create(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@Valid @RequestBody CreateDealerRequest request) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		TenantJpaEntity tenant = dealerService.resolveTenantForMutation(principal, request.tenantId());
		DealerJpaEntity saved =
				dealerService.create(tenant, request.name(), request.email(), request.subscriptionType());
		return DealerResponse.fromEntity(saved);
	}

	@GetMapping("/{id}")
	public DealerResponse getById(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		DealerJpaEntity e = dealerService.getById(principal, id);
		return DealerResponse.fromEntity(e);
	}

	@GetMapping
	public PagedDto<DealerResponse> list(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@RequestParam(required = false) UUID tenantId,
			@PageableDefault(size = 20, sort = "name") Pageable pageable) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		UUID listTenantId = dealerService.resolveListTenant(principal, tenantId);
		return PagedDto.from(
				dealerService.findAll(listTenantId, pageable).map(DealerResponse::fromEntity));
	}

	@PatchMapping("/{id}")
	public DealerResponse patch(
			@AuthenticationPrincipal JwtUserPrincipal principal,
			@PathVariable UUID id,
			@RequestBody PatchDealerRequest request) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		String name = request.name();
		String email = request.email();
		SubscriptionType sub = request.subscriptionType();
		DealerJpaEntity updated = dealerService.patch(principal, id, name, email, sub);
		return DealerResponse.fromEntity(updated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
		if (principal == null) {
			throw new IllegalStateException("Unauthenticated");
		}
		dealerService.delete(principal, id);
	}
}
