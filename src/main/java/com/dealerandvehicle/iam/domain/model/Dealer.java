package com.dealerandvehicle.iam.domain.model;

import java.util.Objects;
import java.util.UUID;

public final class Dealer {

	private final UUID id;
	private final UUID tenantId;
	private final String name;
	private final String email;
	private final SubscriptionType subscriptionType;

	public Dealer(
			UUID id,
			UUID tenantId,
			String name,
			String email,
			SubscriptionType subscriptionType) {
		this.id = id;
		this.tenantId = tenantId;
		this.name = name;
		this.email = email;
		this.subscriptionType = subscriptionType;
	}

	public UUID getId() {
		return id;
	}

	public UUID getTenantId() {
		return tenantId;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public SubscriptionType getSubscriptionType() {
		return subscriptionType;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Dealer dealer = (Dealer) o;
		return Objects.equals(id, dealer.id);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(id);
	}
}
