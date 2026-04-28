package com.dealerandvehicle.iam.infrastructure.config;

import com.dealerandvehicle.iam.infrastructure.security.JwtAuthenticationFilter;
import com.dealerandvehicle.iam.infrastructure.security.TenantHeaderValidationFilter;
import com.dealerandvehicle.iam.infrastructure.security.jwt.JwtTokenService;
import com.dealerandvehicle.iam.web.ApiRoutes;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * <p>{@link PathRequest#toH2Console()} needs the {@code spring-boot-h2console} module on
 * the classpath (Spring Boot 4 split H2 console support out of the core autoconfigure
 * JARs).</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenService jwtTokenService) {
		return new JwtAuthenticationFilter(jwtTokenService);
	}

	@Bean
	public TenantHeaderValidationFilter tenantHeaderValidationFilter() {
		return new TenantHeaderValidationFilter();
	}

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	public SecurityFilterChain h2SecurityFilterChain(HttpSecurity http) throws Exception {
		http
				.securityMatcher(PathRequest.toH2Console())
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(
						c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(
						auth -> auth.anyRequest().permitAll())
				.headers(h -> h.frameOptions(f -> f.sameOrigin()));
		return http.build();
	}

	@Bean
	@Order(Ordered.LOWEST_PRECEDENCE)
	public SecurityFilterChain appSecurityFilterChain(
			HttpSecurity http,
			JwtAuthenticationFilter jwtAuthenticationFilter,
			TenantHeaderValidationFilter tenantHeaderValidationFilter) throws Exception {
		http
				.csrf(AbstractHttpConfigurer::disable)
				.sessionManagement(
						c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(
						auth -> auth
								.requestMatchers(ApiRoutes.API_V1 + "/auth/login")
								.permitAll()
								.anyRequest()
								.authenticated())
				.httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.headers(h -> h.frameOptions(f -> f.sameOrigin()));
		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
		http.addFilterAfter(tenantHeaderValidationFilter, JwtAuthenticationFilter.class);
		return http.build();
	}
}
