package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateVehicleRequest(
		@NotBlank String model,
		@NotNull @Positive BigDecimal price,
		@NotNull VehicleStatus status,
		@NotNull UUID dealerId,
		UUID tenantId) {
}
