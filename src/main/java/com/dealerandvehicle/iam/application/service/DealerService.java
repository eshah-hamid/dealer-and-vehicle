package com.dealerandvehicle.iam.application.service;

import com.dealerandvehicle.iam.domain.exception.DealerAccessDeniedException;
import com.dealerandvehicle.iam.domain.exception.DealerNotFoundException;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.DealerJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.DealerJpaRepository;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.TenantJpaRepository;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtUserPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DealerService {

	private final DealerJpaRepository dealerRepository;
	private final TenantJpaRepository tenantRepository;

	public DealerService(DealerJpaRepository dealerRepository, TenantJpaRepository tenantRepository) {
		this.dealerRepository = dealerRepository;
		this.tenantRepository = tenantRepository;
	}

	@Transactional(readOnly = true)
	public DealerJpaEntity getById(JwtUserPrincipal principal, UUID dealerId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			return dealerRepository
					.fetchByIdWithTenant(dealerId)
					.orElseThrow(DealerNotFoundException::new);
		}
		requireTenantContext(principal);
		return dealerRepository
				.findByIdAndTenant_Id(dealerId, principal.tenantId())
				.orElseThrow(DealerNotFoundException::new);
	}

	@Transactional(readOnly = true)
	public Page<DealerJpaEntity> findAll(UUID tenantId, Pageable pageable) {
		return dealerRepository.findAllByTenant_Id(tenantId, pageable);
	}

	/**
	 * Counts dealers per {@link SubscriptionType}.
	 *
	 * @param tenantId {@code null} for <strong>platform-wide</strong> totals (every tenant).
	 *     Non-null restricts to dealers in that tenant only.
	 */
	@Transactional(readOnly = true)
	public Map<SubscriptionType, Long> countDealersBySubscription(UUID tenantId) {
		if (tenantId != null && tenantRepository.findById(tenantId).isEmpty()) {
			throw new IllegalArgumentException("tenant not found");
		}
		EnumMap<SubscriptionType, Long> out = new EnumMap<>(SubscriptionType.class);
		for (SubscriptionType st : SubscriptionType.values()) {
			out.put(st, 0L);
		}
		List<Object[]> rows = dealerRepository.countBySubscriptionGrouped(tenantId);
		for (Object[] row : rows) {
			SubscriptionType st = (SubscriptionType) row[0];
			out.put(st, ((Number) row[1]).longValue());
		}
		return out;
	}

	@Transactional
	public DealerJpaEntity create(
			TenantJpaEntity tenant,
			String name,
			String email,
			SubscriptionType subscriptionType) {
		String normalizedEmail = email.trim().toLowerCase();
		if (dealerRepository.existsByTenant_IdAndEmail(tenant.getId(), normalizedEmail)) {
			throw new DataIntegrityViolationException("duplicate email");
		}
		DealerJpaEntity dealer = new DealerJpaEntity(
				UUID.randomUUID(),
				tenant,
				name.trim(),
				normalizedEmail,
				subscriptionType);
		return dealerRepository.save(dealer);
	}

	public TenantJpaEntity resolveTenantForMutation(JwtUserPrincipal principal, UUID bodyTenantId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			if (bodyTenantId == null) {
				throw new IllegalArgumentException("tenantId is required for this operation");
			}
			return tenantRepository
					.findById(bodyTenantId)
					.orElseThrow(() -> new IllegalArgumentException("tenant not found"));
		}
		requireTenantContext(principal);
		return tenantRepository
				.findById(principal.tenantId())
				.orElseThrow(() -> new IllegalStateException("tenant not found for user"));
	}

	public UUID resolveListTenant(JwtUserPrincipal principal, UUID queryTenantId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			if (queryTenantId == null) {
				throw new IllegalArgumentException("tenantId query parameter is required");
			}
			return tenantRepository
					.findById(queryTenantId)
					.map(TenantJpaEntity::getId)
					.orElseThrow(() -> new IllegalArgumentException("tenant not found"));
		}
		requireTenantContext(principal);
		return principal.tenantId();
	}

	@Transactional
	public DealerJpaEntity patch(
			JwtUserPrincipal principal,
			UUID dealerId,
			String name,
			String email,
			SubscriptionType subscriptionType) {
		DealerJpaEntity dealer = loadWritableDealer(principal, dealerId);
		if (name == null && email == null && subscriptionType == null) {
			throw new IllegalArgumentException("at least one field must be provided");
		}
		if (name != null) {
			dealer.setName(name.trim());
		}
		if (subscriptionType != null) {
			dealer.setSubscriptionType(subscriptionType);
		}
		if (email != null) {
			String normalized = email.trim().toLowerCase();
			UUID tid = dealer.getTenant().getId();
			if (!normalized.equals(dealer.getEmail())
					&& dealerRepository.countDealersWithSameEmailExcluding(tid, normalized, dealer.getId()) > 0) {
				throw new DataIntegrityViolationException("duplicate email");
			}
			dealer.setEmail(normalized);
		}
		return dealerRepository.save(dealer);
	}

	@Transactional
	public void delete(JwtUserPrincipal principal, UUID dealerId) {
		DealerJpaEntity dealer = loadWritableDealer(principal, dealerId);
		dealerRepository.delete(dealer);
	}

	private DealerJpaEntity loadWritableDealer(JwtUserPrincipal principal, UUID dealerId) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			return dealerRepository
					.fetchByIdWithTenant(dealerId)
					.orElseThrow(DealerNotFoundException::new);
		}
		requireTenantContext(principal);
		return dealerRepository
				.findByIdAndTenant_Id(dealerId, principal.tenantId())
				.orElseThrow(DealerNotFoundException::new);
	}

	private void requireTenantContext(JwtUserPrincipal principal) {
		if (principal.role() == Role.GLOBAL_ADMIN) {
			throw new IllegalStateException("global admin must use explicit tenant endpoints");
		}
		if (principal.tenantId() == null) {
			throw new DealerAccessDeniedException();
		}
	}
}
