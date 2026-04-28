package com.dealerandvehicle.iam.infrastructure.persistence;

import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.VehicleJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class VehicleSpecifications {

	private VehicleSpecifications() {
	}

	public static Specification<VehicleJpaEntity> inTenantFiltered(
			UUID tenantId,
			String model,
			VehicleStatus status,
			BigDecimal priceMin,
			BigDecimal priceMax,
			SubscriptionType dealerSubscriptionType) {
		return (root, query, cb) -> {
			List<Predicate> preds = new ArrayList<>();
			preds.add(cb.equal(root.get("tenant").get("id"), tenantId));
			if (dealerSubscriptionType != null) {
				preds.add(
						cb.equal(
								root.get("dealer").get("subscriptionType"),
								dealerSubscriptionType));
			}
			if (model != null && !model.isBlank()) {
				/* Exact match (case-insensitive): substring LIKE would match e.g. "Model S" inside "Model S+". */
				preds.add(
						cb.equal(
								cb.lower(root.get("model")),
								model.strip().toLowerCase()));
			}
			if (status != null) {
				preds.add(cb.equal(root.get("status"), status));
			}
			if (priceMin != null) {
				preds.add(cb.greaterThanOrEqualTo(root.get("price"), priceMin));
			}
			if (priceMax != null) {
				preds.add(cb.lessThanOrEqualTo(root.get("price"), priceMax));
			}
			return cb.and(preds.toArray(Predicate[]::new));
		};
	}
}
