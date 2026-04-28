package com.dealerandvehicle.iam.infrastructure.persistence.repository;

import com.dealerandvehicle.iam.infrastructure.persistence.entity.DealerJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DealerJpaRepository extends JpaRepository<DealerJpaEntity, UUID> {

	@EntityGraph(attributePaths = "tenant")
	Page<DealerJpaEntity> findAllByTenant_Id(UUID tenantId, Pageable pageable);

	@EntityGraph(attributePaths = "tenant")
	Optional<DealerJpaEntity> findByIdAndTenant_Id(UUID id, UUID tenantId);

	boolean existsByTenant_IdAndEmail(UUID tenantId, String email);

	@Query(
			"select count(d) from DealerJpaEntity d where "
					+ "d.tenant.id = :tenantId and d.email = :email and d.id <> :excludeId")
	long countDealersWithSameEmailExcluding(
			@Param("tenantId") UUID tenantId,
			@Param("email") String email,
			@Param("excludeId") UUID excludeId);

	@Query(
			"select d from DealerJpaEntity d join fetch d.tenant t where d.id = :id")
	Optional<DealerJpaEntity> fetchByIdWithTenant(@Param("id") UUID id);

	@Query(
			"select d.subscriptionType, count(d) from DealerJpaEntity d "
					+ "where (:tenantId is null or d.tenant.id = :tenantId) "
					+ "group by d.subscriptionType")
	List<Object[]> countBySubscriptionGrouped(@Param("tenantId") UUID tenantId);
}
