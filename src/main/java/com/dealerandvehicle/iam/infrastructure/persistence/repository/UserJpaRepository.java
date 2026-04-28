package com.dealerandvehicle.iam.infrastructure.persistence.repository;

import com.dealerandvehicle.iam.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

	@Query("select u from UserJpaEntity u left join fetch u.tenant where u.username = :username")
	Optional<UserJpaEntity> findByUsername(@Param("username") String username);

	boolean existsByUsername(String username);
}
