package com.dealerandvehicle.iam.infrastructure.persistence.repository;

import com.dealerandvehicle.iam.infrastructure.persistence.entity.VehicleJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface VehicleJpaRepository extends JpaRepository<VehicleJpaEntity, UUID>, JpaSpecificationExecutor<VehicleJpaEntity> {

	@EntityGraph(attributePaths = {"tenant", "dealer"})
	@Override
	Page<VehicleJpaEntity> findAll(Specification<VehicleJpaEntity> spec, Pageable pageable);

	@EntityGraph(attributePaths = {"tenant", "dealer"})
	Optional<VehicleJpaEntity> findByIdAndTenant_Id(UUID id, UUID tenantId);

	@Query(
			"select v from VehicleJpaEntity v join fetch v.tenant join fetch v.dealer where v.id = :id")
	Optional<VehicleJpaEntity> fetchByIdWithAssociations(@Param("id") UUID id);
}
