package com.dealerandvehicle.iam.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ JwtProperties.class, SeedDataProperties.class })
public class IamConfiguration {
}
