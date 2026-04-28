package com.dealerandvehicle.iam.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public final class Vehicle {

	private final UUID id;
	private final UUID tenantId;
	private final UUID dealerId;
	private final String model;
	private final BigDecimal price;
	private final VehicleStatus status;

	public Vehicle(
			UUID id,
			UUID tenantId,
			UUID dealerId,
			String model,
			BigDecimal price,
			VehicleStatus status) {
		this.id = id;
		this.tenantId = tenantId;
		this.dealerId = dealerId;
		this.model = model;
		this.price = price;
		this.status = status;
	}

	public UUID getId() {
		return id;
	}

	public UUID getTenantId() {
		return tenantId;
	}

	public UUID getDealerId() {
		return dealerId;
	}

	public String getModel() {
		return model;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public VehicleStatus getStatus() {
		return status;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Vehicle vehicle = (Vehicle) o;
		return Objects.equals(id, vehicle.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
