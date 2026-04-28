package com.dealerandvehicle.iam.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.dealerandvehicle.iam.domain.model.VehicleStatus;

import java.math.BigDecimal;
import java.util.UUID;

/** Omit fields or send {@code null} to leave unchanged. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PatchVehicleRequest(
		String model, BigDecimal price, VehicleStatus status, UUID dealerId) {
}
