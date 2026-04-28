package com.dealerandvehicle.iam.infrastructure.persistence.entity;

import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(
		name = "dealers",
		indexes = @Index(name = "idx_dealers_tenant_id", columnList = "tenant_id"),
		uniqueConstraints =
				@UniqueConstraint(
						name = "uk_dealers_tenant_email",
						columnNames = {"tenant_id", "email"}))
public class DealerJpaEntity {

	@Id
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "tenant_id", nullable = false)
	private TenantJpaEntity tenant;

	@Column(nullable = false, length = 255)
	private String name;

	@Column(nullable = false, length = 320)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(name = "subscription_type", nullable = false, length = 32)
	private SubscriptionType subscriptionType;

	protected DealerJpaEntity() {
	}

	public DealerJpaEntity(
			UUID id,
			TenantJpaEntity tenant,
			String name,
			String email,
			SubscriptionType subscriptionType) {
		this.id = id;
		this.tenant = tenant;
		this.name = name;
		this.email = email;
		this.subscriptionType = subscriptionType;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public SubscriptionType getSubscriptionType() {
		return subscriptionType;
	}

	public void setSubscriptionType(SubscriptionType subscriptionType) {
		this.subscriptionType = subscriptionType;
	}
}
