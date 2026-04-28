package com.dealerandvehicle.iam.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "iam.seed")
public class SeedDataProperties {

	private String globalAdminUsername = "globaladmin";
	private String globalAdminPassword = "ChangeMe!123";

	public String getGlobalAdminUsername() {
		return globalAdminUsername;
	}

	public void setGlobalAdminUsername(String globalAdminUsername) {
		this.globalAdminUsername = globalAdminUsername;
	}

	public String getGlobalAdminPassword() {
		return globalAdminPassword;
	}

	public void setGlobalAdminPassword(String globalAdminPassword) {
		this.globalAdminPassword = globalAdminPassword;
	}
}
