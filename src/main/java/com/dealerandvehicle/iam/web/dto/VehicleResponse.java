package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.VehicleJpaEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record VehicleResponse(
		UUID id,
		UUID tenantId,
		UUID dealerId,
		String model,
		BigDecimal price,
		VehicleStatus status) {

	public static VehicleResponse fromEntity(VehicleJpaEntity e) {
		return new VehicleResponse(
				e.getId(),
				e.getTenant().getId(),
				e.getDealer().getId(),
				e.getModel(),
				e.getPrice(),
				e.getStatus());
	}
}
