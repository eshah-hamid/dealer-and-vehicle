package com.dealerandvehicle.iam.application.port;

import com.dealerandvehicle.iam.domain.model.User;

public interface TokenServicePort {

	String createAccessToken(User user);
}
