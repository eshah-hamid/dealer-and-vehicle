package com.dealerandvehicle.iam.infrastructure.persistence.adapter;

import com.dealerandvehicle.iam.application.port.TenantRepositoryPort;
import com.dealerandvehicle.iam.domain.model.Tenant;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.mapper.TenantEntityMapper;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.TenantJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TenantRepositoryAdapter implements TenantRepositoryPort {

	private final TenantJpaRepository jpa;
	private final TenantEntityMapper mapper;

	public TenantRepositoryAdapter(TenantJpaRepository jpa, TenantEntityMapper mapper) {
		this.jpa = jpa;
		this.mapper = mapper;
	}

	@Override
	public Tenant save(Tenant tenant) {
		TenantJpaEntity entity = mapper.toNewEntity(tenant);
		return mapper.toDomain(jpa.save(entity));
	}

	@Override
	public Optional<Tenant> findById(UUID id) {
		return jpa.findById(id).map(mapper::toDomain);
	}

	@Override
	public Optional<Tenant> findByName(String name) {
		return jpa.findByName(name).map(mapper::toDomain);
	}
}
