package com.dealerandvehicle.iam.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.dealerandvehicle.iam.domain.model.SubscriptionType;

/**
 * Omit fields or send {@code null} to leave unchanged. At least one field must be sent for update.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PatchDealerRequest(String name, String email, SubscriptionType subscriptionType) {
}
