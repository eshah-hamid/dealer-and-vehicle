package com.dealerandvehicle.iam.infrastructure.persistence.repository;

import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TenantJpaRepository extends JpaRepository<TenantJpaEntity, UUID> {

	Optional<TenantJpaEntity> findByName(String name);
}
