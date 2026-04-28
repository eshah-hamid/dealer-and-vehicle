package com.dealerandvehicle.iam.application.service;

import com.dealerandvehicle.iam.domain.exception.DealerAccessDeniedException;
import com.dealerandvehicle.iam.domain.exception.VehicleNotFoundException;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import com.dealerandvehicle.iam.infrastructure.persistence.VehicleSpecifications;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.DealerJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.VehicleJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.DealerJpaRepository;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.VehicleJpaRepository;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class VehicleService {

	private final VehicleJpaRepository vehicleRepository;
	private final DealerJpaRepository dealerRepository;
	private final DealerService dealerService;

	public VehicleService(
			VehicleJpaRepository vehicleRepository,
			DealerJpaRepository dealerRepository,
			DealerService dealerService) {
		this.vehicleRepository = vehicleRepository;
		this.dealerRepository = dealerRepository;
		this.dealerService = dealerService;
	}

	@Transactional(readOnly = true)
	public VehicleJpaEntity getById(JwtUserPrincipal principal, UUID vehicleId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			return vehicleRepository
					.fetchByIdWithAssociations(vehicleId)
					.orElseThrow(VehicleNotFoundException::new);
		}
		requireTenantContext(principal);
		return vehicleRepository
				.findByIdAndTenant_Id(vehicleId, principal.tenantId())
				.orElseThrow(VehicleNotFoundException::new);
	}

	@Transactional(readOnly = true)
	public Page<VehicleJpaEntity> findFiltered(
			UUID listTenantId,
			String model,
			VehicleStatus status,
			BigDecimal priceMin,
			BigDecimal priceMax,
			SubscriptionType dealerSubscriptionType,
			Pageable pageable) {
		if (priceMin != null && priceMax != null && priceMin.compareTo(priceMax) > 0) {
			throw new IllegalArgumentException("priceMin must be <= priceMax");
		}
		return vehicleRepository.findAll(
				VehicleSpecifications.inTenantFiltered(
						listTenantId, model, status, priceMin, priceMax, dealerSubscriptionType),
				pageable);
	}

	/** Alias for callers that omit dealer subscription filtering (subscription = {@code null}). */
	public Page<VehicleJpaEntity> findFiltered(
			UUID listTenantId,
			String model,
			VehicleStatus status,
			BigDecimal priceMin,
			BigDecimal priceMax,
			Pageable pageable) {
		return findFiltered(listTenantId, model, status, priceMin, priceMax, null, pageable);
	}

	@Transactional
	public VehicleJpaEntity create(
			TenantJpaEntity tenant,
			UUID dealerId,
			String model,
			BigDecimal price,
			VehicleStatus status) {
		DealerJpaEntity dealer =
				dealerRepository
						.findByIdAndTenant_Id(dealerId, tenant.getId())
						.orElseThrow(() -> new IllegalArgumentException("dealer not found in this tenant"));
		VehicleJpaEntity vehicle =
				new VehicleJpaEntity(UUID.randomUUID(), tenant, dealer, model.trim(), price, status);
		return vehicleRepository.save(vehicle);
	}

	@Transactional
	public VehicleJpaEntity patch(
			JwtUserPrincipal principal,
			UUID vehicleId,
			String model,
			BigDecimal price,
			VehicleStatus status,
			UUID dealerId) {
		VehicleJpaEntity entity = loadWritableVehicle(principal, vehicleId);
		if (model == null && price == null && status == null && dealerId == null) {
			throw new IllegalArgumentException("at least one field must be provided");
		}
		if (model != null) {
			entity.setModel(model.trim());
		}
		if (price != null) {
			entity.setPrice(price);
		}
		if (status != null) {
			entity.setStatus(status);
		}
		if (dealerId != null) {
			UUID tid = entity.getTenant().getId();
			DealerJpaEntity dealer =
					dealerRepository
							.findByIdAndTenant_Id(dealerId, tid)
							.orElseThrow(() -> new IllegalArgumentException("dealer not found in this tenant"));
			entity.setDealer(dealer);
		}
		try {
			return vehicleRepository.save(entity);
		} catch (DataIntegrityViolationException e) {
			throw e;
		}
	}

	@Transactional
	public void delete(JwtUserPrincipal principal, UUID vehicleId) {
		VehicleJpaEntity entity = loadWritableVehicle(principal, vehicleId);
		vehicleRepository.delete(entity);
	}

	private VehicleJpaEntity loadWritableVehicle(JwtUserPrincipal principal, UUID vehicleId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			return vehicleRepository
					.fetchByIdWithAssociations(vehicleId)
					.orElseThrow(VehicleNotFoundException::new);
		}
		requireTenantContext(principal);
		return vehicleRepository
				.findByIdAndTenant_Id(vehicleId, principal.tenantId())
				.orElseThrow(VehicleNotFoundException::new);
	}

	private void requireTenantContext(JwtUserPrincipal principal) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			throw new IllegalStateException("global admin must use explicit tenant endpoints");
		}
		if (principal.tenantId() == null) {
			throw new DealerAccessDeniedException();
		}
	}

	public TenantJpaEntity resolveTenantForMutation(JwtUserPrincipal principal, UUID bodyTenantId) {
		return dealerService.resolveTenantForMutation(principal, bodyTenantId);
	}

	public UUID resolveListTenant(JwtUserPrincipal principal, UUID queryTenantId) {
		return dealerService.resolveListTenant(principal, queryTenantId);
	}
}
