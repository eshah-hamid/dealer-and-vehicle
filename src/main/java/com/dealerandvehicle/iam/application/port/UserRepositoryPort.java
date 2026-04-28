package com.dealerandvehicle.iam.application.port;

import com.dealerandvehicle.iam.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {

	User save(User user);

	Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);
}
