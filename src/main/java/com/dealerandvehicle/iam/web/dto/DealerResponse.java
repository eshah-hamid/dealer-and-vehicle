package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.DealerJpaEntity;

import java.util.UUID;

public record DealerResponse(
		UUID id,
		UUID tenantId,
		String name,
		String email,
		SubscriptionType subscriptionType) {

	public static DealerResponse fromEntity(DealerJpaEntity e) {
		return new DealerResponse(
				e.getId(),
				e.getTenant().getId(),
				e.getName(),
				e.getEmail(),
				e.getSubscriptionType());
	}
}
