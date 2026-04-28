package com.dealerandvehicle.iam.infrastructure.persistence.entity;

import com.dealerandvehicle.iam.domain.model.VehicleStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
		name = "vehicles",
		indexes = {
			@Index(name = "idx_vehicles_tenant_id", columnList = "tenant_id"),
			@Index(name = "idx_vehicles_dealer_id", columnList = "dealer_id")
		})
public class VehicleJpaEntity {

	@Id
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	private TenantJpaEntity tenant;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "dealer_id", nullable = false)
	private DealerJpaEntity dealer;

	@Column(nullable = false, length = 255)
	private String model;

	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal price;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 32)
	private VehicleStatus status;

	protected VehicleJpaEntity() {
	}

	public VehicleJpaEntity(
			UUID id,
			TenantJpaEntity tenant,
			DealerJpaEntity dealer,
			String model,
			BigDecimal price,
			VehicleStatus status) {
		this.id = id;
		this.tenant = tenant;
		this.dealer = dealer;
		this.model = model;
		this.price = price;
		this.status = status;
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public TenantJpaEntity getTenant() {
		return tenant;
	}

	public void setTenant(TenantJpaEntity tenant) {
		this.tenant = tenant;
	}

	public DealerJpaEntity getDealer() {
		return dealer;
	}

	public void setDealer(DealerJpaEntity dealer) {
		this.dealer = dealer;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public VehicleStatus getStatus() {
		return status;
	}

	public void setStatus(VehicleStatus status) {
		this.status = status;
	}
}
