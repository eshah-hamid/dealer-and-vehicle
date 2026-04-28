package com.dealerandvehicle.iam.infrastructure.persistence.mapper;

import com.dealerandvehicle.iam.domain.model.User;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserEntityMapper {

	public User toDomain(UserJpaEntity entity) {
		if (entity == null) {
			return null;
		}
		UUID tenantId = entity.getTenant() != null ? entity.getTenant().getId() : null;
		return new User(
				entity.getId(),
				entity.getUsername(),
				entity.getPasswordHash(),
				tenantId,
				entity.getRole());
	}

	public UserJpaEntity toNewEntity(User domain, TenantJpaEntity tenant) {
		return new UserJpaEntity(
				domain.getId(),
				domain.getUsername(),
				domain.getPasswordHash(),
				tenant,
				domain.getRole());
	}
}
