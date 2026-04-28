package com.dealerandvehicle.iam.application.port;

import com.dealerandvehicle.iam.domain.model.Tenant;

import java.util.Optional;
import java.util.UUID;

public interface TenantRepositoryPort {

	Tenant save(Tenant tenant);

	Optional<Tenant> findById(UUID id);

	Optional<Tenant> findByName(String name);
}
