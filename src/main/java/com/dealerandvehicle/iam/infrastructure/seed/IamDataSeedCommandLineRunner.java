package com.dealerandvehicle.iam.infrastructure.seed;

import com.dealerandvehicle.iam.application.port.PasswordEncoderPort;
import com.dealerandvehicle.iam.application.port.TenantRepositoryPort;
import com.dealerandvehicle.iam.application.port.UserRepositoryPort;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.Tenant;
import com.dealerandvehicle.iam.domain.model.User;
import com.dealerandvehicle.iam.infrastructure.config.SeedDataProperties;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Idempotent: three hardcoded {@link Tenant}s, then one {@link Role#GLOBAL_ADMIN} (no tenant).
 */
@Component
@Order(10)
public class IamDataSeedCommandLineRunner implements CommandLineRunner {

	private final TenantRepositoryPort tenantRepository;
	private final UserRepositoryPort userRepository;
	private final PasswordEncoderPort passwordEncoder;
	private final SeedDataProperties seed;

	public IamDataSeedCommandLineRunner(
			TenantRepositoryPort tenantRepository,
			UserRepositoryPort userRepository,
			PasswordEncoderPort passwordEncoder,
			SeedDataProperties seed) {
		this.tenantRepository = tenantRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.seed = seed;
	}

	@Override
	public void run(String... args) {
		for (Tenant t : SeededTenantDefinitions.ALL) {
			if (tenantRepository.findByName(t.getName()).isEmpty()) {
				tenantRepository.save(t);
			}
		}
		if (!userRepository.existsByUsername(seed.getGlobalAdminUsername())) {
			String hash = passwordEncoder.encode(seed.getGlobalAdminPassword());
			userRepository.save(
					new User(
							UUID.randomUUID(),
							seed.getGlobalAdminUsername(),
							hash,
							null,
							Role.GLOBAL_ADMIN));
		}
	}
}
