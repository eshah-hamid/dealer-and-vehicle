package com.dealerandvehicle.iam.web.dto;

import com.dealerandvehicle.iam.domain.model.SubscriptionType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateDealerRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotNull SubscriptionType subscriptionType,
		UUID tenantId) {
}
