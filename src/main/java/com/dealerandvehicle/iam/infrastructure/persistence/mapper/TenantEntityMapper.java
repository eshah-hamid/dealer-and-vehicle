package com.dealerandvehicle.iam.infrastructure.persistence.mapper;

import com.dealerandvehicle.iam.domain.model.Tenant;
import com.dealerandvehicle.iam.infrastructure.persistence.entity.TenantJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class TenantEntityMapper {

	public Tenant toDomain(TenantJpaEntity entity) {
		if (entity == null) {
			return null;
		}
		return new Tenant(
				entity.getId(),
				entity.getName(),
				entity.getStatus(),
				entity.getLineOfBusiness(),
				entity.getOperatingRegion(),
				entity.getServicePlan());
	}

	public TenantJpaEntity toNewEntity(Tenant domain) {
		return new TenantJpaEntity(
				domain.getId(),
				domain.getName(),
				domain.getStatus(),
				domain.getLineOfBusiness(),
				domain.getOperatingRegion(),
				domain.getServicePlan());
	}
}
