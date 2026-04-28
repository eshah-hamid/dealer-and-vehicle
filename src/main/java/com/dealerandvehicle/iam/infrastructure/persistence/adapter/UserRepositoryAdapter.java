package com.dealerandvehicle.iam.infrastructure.persistence.adapter;

import com.dealerandvehicle.iam.application.port.UserRepositoryPort;
import com.dealerandvehicle.iam.domain.model.User;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.UserJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.mapper.UserEntityMapper;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.TenantJpaRepository;
import com.dealerandvehicle.iam.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

	private final UserJpaRepository userJpa;
	private final TenantJpaRepository tenantJpa;
	private final UserEntityMapper userMapper;

	public UserRepositoryAdapter(
			UserJpaRepository userJpa,
			TenantJpaRepository tenantJpa,
			UserEntityMapper userMapper) {
		this.userJpa = userJpa;
		this.tenantJpa = tenantJpa;
		this.userMapper = userMapper;
	}

	@Override
	public User save(User user) {
		TenantJpaEntity tenant = user.getTenantId()
				.map(tenantJpa::getReferenceById)
				.orElse(null);
		UserJpaEntity entity = userMapper.toNewEntity(user, tenant);
		return userMapper.toDomain(userJpa.save(entity));
	}

	@Override
	public Optional<User> findByUsername(String username) {
		return userJpa.findByUsername(username).map(userMapper::toDomain);
	}

	@Override
	public boolean existsByUsername(String username) {
		return userJpa.existsByUsername(username);
	}
}
