package com.dealerandvehicle.iam.domain.model;

import java.util.Objects;
import java.util.UUID;

public final class Tenant {

	private final UUID id;
	private final String name;
	private final TenantStatus status;
	private final TenantLineOfBusiness lineOfBusiness;
	private final TenantOperatingRegion operatingRegion;
	private final TenantServicePlan servicePlan;

	public Tenant(
			UUID id,
			String name,
			TenantStatus status,
			TenantLineOfBusiness lineOfBusiness,
			TenantOperatingRegion operatingRegion,
			TenantServicePlan servicePlan) {
		this.id = id;
		this.name = name;
		this.status = status;
		this.lineOfBusiness = lineOfBusiness;
		this.operatingRegion = operatingRegion;
		this.servicePlan = servicePlan;
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public TenantStatus getStatus() {
		return status;
	}

	public TenantLineOfBusiness getLineOfBusiness() {
		return lineOfBusiness;
	}

	public TenantOperatingRegion getOperatingRegion() {
		return operatingRegion;
	}

	public TenantServicePlan getServicePlan() {
		return servicePlan;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Tenant tenant = (Tenant) o;
		return Objects.equals(id, tenant.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
