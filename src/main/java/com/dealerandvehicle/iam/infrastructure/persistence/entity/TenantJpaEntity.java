package com.dealerandvehicle.iam.infrastructure.persistence.entity;

import com.dealerandvehicle.iam.domain.model.TenantLineOfBusiness;
import com.dealerandvehicle.iam.domain.model.TenantOperatingRegion;
import com.dealerandvehicle.iam.domain.model.TenantServicePlan;
import com.dealerandvehicle.iam.domain.model.TenantStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "tenants")
public class TenantJpaEntity {

	@Id
	private UUID id;

	@Column(nullable = false, length = 255)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private TenantStatus status;

	@Enumerated(EnumType.STRING)
	@Column(name = "line_of_business", nullable = false, length = 64)
	private TenantLineOfBusiness lineOfBusiness;

	@Enumerated(EnumType.STRING)
	@Column(name = "operating_region", nullable = false, length = 64)
	private TenantOperatingRegion operatingRegion;

	@Enumerated(EnumType.STRING)
	@Column(name = "service_plan", nullable = false, length = 64)
	private TenantServicePlan servicePlan;

	protected TenantJpaEntity() {
	}

	public TenantJpaEntity(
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

	public void setId(UUID id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public TenantStatus getStatus() {
		return status;
	}

	public void setStatus(TenantStatus status) {
		this.status = status;
	}

	public TenantLineOfBusiness getLineOfBusiness() {
		return lineOfBusiness;
	}

	public void setLineOfBusiness(TenantLineOfBusiness lineOfBusiness) {
		this.lineOfBusiness = lineOfBusiness;
	}

	public TenantOperatingRegion getOperatingRegion() {
		return operatingRegion;
	}

	public void setOperatingRegion(TenantOperatingRegion operatingRegion) {
		this.operatingRegion = operatingRegion;
	}

	public TenantServicePlan getServicePlan() {
		return servicePlan;
	}

	public void setServicePlan(TenantServicePlan servicePlan) {
		this.servicePlan = servicePlan;
	}
}
