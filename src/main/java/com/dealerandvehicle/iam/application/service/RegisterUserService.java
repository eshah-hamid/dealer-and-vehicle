package com.dealerandvehicle.iam.application.service;

import com.dealerandvehicle.iam.application.dto.AuthResultDto;
import com.dealerandvehicle.iam.application.dto.RegisterUserCommand;
import com.dealerandvehicle.iam.application.port.PasswordEncoderPort;
import com.dealerandvehicle.iam.application.port.TenantRepositoryPort;
import com.dealerandvehicle.iam.application.port.TokenServicePort;
import com.dealerandvehicle.iam.application.port.UserRepositoryPort;
import com.dealerandvehicle.iam.domain.exception.RegistrationForbiddenException;
import com.dealerandvehicle.iam.domain.exception.RegistrationNotAllowedException;
import com.dealerandvehicle.iam.domain.exception.UserAlreadyExistsException;
import com.dealerandvehicle.iam.domain.model.Role;
import com.dealerandvehicle.iam.domain.model.Tenant;
import com.dealerandvehicle.iam.domain.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RegisterUserService {

	private final UserRepositoryPort userRepository;
	private final TenantRepositoryPort tenantRepository;
	private final PasswordEncoderPort passwordEncoder;
	private final TokenServicePort tokenService;

	public RegisterUserService(
			UserRepositoryPort userRepository,
			TenantRepositoryPort tenantRepository,
			PasswordEncoderPort passwordEncoder,
			TokenServicePort tokenService) {
		this.userRepository = userRepository;
		this.tenantRepository = tenantRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	/**
	 * @param registrarRole caller role from JWT (tenant roles must match {@code registrarTenantId})
	 * @param registrarTenantId {@code null} only for {@link Role#GLOBAL_ADMIN}
	 */
	@Transactional
	public AuthResultDto register(RegisterUserCommand command, Role registrarRole, UUID registrarTenantId) {
		if (userRepository.existsByUsername(command.username())) {
			throw new UserAlreadyExistsException(command.username());
		}

		User saved =
				switch (registrarRole) {
					case GLOBAL_ADMIN ->
							registerUnderGlobalAdmin(
									command.username(),
									command.password(),
									command.role(),
									command.tenantName());
					case TENANT_ADMIN ->
							registerUnderTenantAdmin(
									command.username(),
									command.password(),
									command.role(),
									registrarTenantId);
					case TENANT_USER ->
							registerUnderTenantUser(
									command.username(),
									command.password(),
									command.role(),
									registrarTenantId);
				};
		return new AuthResultDto(tokenService.createAccessToken(saved));
	}

	private User registerUnderTenantUser(
			String username, String password, Role requestedRole, UUID registrarTenantId) {
		if (requestedRole != Role.TENANT_USER) {
			throw new RegistrationForbiddenException("Tenant users may only create TENANT_USER accounts");
		}
		Tenant tenant = loadTenant(registrarTenantId);
		return persist(username, password, Role.TENANT_USER, tenant.getId());
	}

	private User registerUnderTenantAdmin(
			String username, String password, Role requestedRole, UUID registrarTenantId) {
		if (requestedRole != Role.TENANT_ADMIN && requestedRole != Role.TENANT_USER) {
			throw new RegistrationForbiddenException(
					"Tenant admins may only create TENANT_ADMIN or TENANT_USER accounts");
		}
		Tenant tenant = loadTenant(registrarTenantId);
		return persist(username, password, requestedRole, tenant.getId());
	}

	private User registerUnderGlobalAdmin(
			String username, String password, Role requestedRole, String tenantName) {
		if (requestedRole == Role.GLOBAL_ADMIN) {
			return persistGlobalAdmin(username, password);
		}
		if (requestedRole != Role.TENANT_ADMIN && requestedRole != Role.TENANT_USER) {
			throw new RegistrationForbiddenException(
					"This role cannot be assigned by GLOBAL_ADMIN registration");
		}
		if (tenantName == null || tenantName.isBlank()) {
			throw new RegistrationNotAllowedException(
					"tenantName is required when assigning TENANT_ADMIN or TENANT_USER");
		}
		Tenant tenant =
				tenantRepository
						.findByName(tenantName.strip())
						.orElseThrow(
								() -> new RegistrationNotAllowedException(
										"Unknown tenant name — it must match a registered tenant exactly."));
		return persist(username, password, requestedRole, tenant.getId());
	}

	private Tenant loadTenant(UUID tenantId) {
		if (tenantId == null) {
			throw new RegistrationNotAllowedException("Caller has no tenant in token");
		}
		return tenantRepository
				.findById(tenantId)
				.orElseThrow(() -> new RegistrationNotAllowedException("Unknown tenant"));
	}

	private User persist(String username, String password, Role role, UUID tenantId) {
		String hash = passwordEncoder.encode(password);
		User user = new User(UUID.randomUUID(), username, hash, tenantId, role);
		return userRepository.save(user);
	}

	private User persistGlobalAdmin(String username, String password) {
		String hash = passwordEncoder.encode(password);
		User user = new User(UUID.randomUUID(), username, hash, null, Role.GLOBAL_ADMIN);
		return userRepository.save(user);
	}
}
