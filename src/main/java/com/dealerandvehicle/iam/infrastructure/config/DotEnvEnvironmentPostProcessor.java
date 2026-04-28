package com.dealerandvehicle.iam.infrastructure.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Loads optional {@code .env} in the process working directory (project root when running {@code ./mvnw}),
 * BEFORE most config. Keys use the same dotted form as {@code application.properties}, e.g.
 * {@code iam.jwt.secret=...}. Lines beginning with {@code #} are comments; UTF-8.
 */
@Order(0)
public class DotEnvEnvironmentPostProcessor implements EnvironmentPostProcessor {

	private static final String PROPERTY_SOURCE_NAME = "dotEnvFile";

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		Path path = Paths.get(System.getProperty("user.dir"), ".env").normalize();
		if (!Files.isRegularFile(path)) {
			return;
		}
		Map<String, Object> map = new LinkedHashMap<>();
		try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			parseDotenv(reader, map);
		} catch (IOException e) {
			throw new UncheckedIOException(path.toString(), e);
		}
		if (!map.isEmpty()) {
			MutablePropertySources sources = environment.getPropertySources();
			sources.addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, map));
		}
	}

	private static void parseDotenv(BufferedReader reader, Map<String, Object> map) throws IOException {
		String line;
		while ((line = reader.readLine()) != null) {
			line = line.stripTrailing();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			if (line.regionMatches(true, 0, "export ", 0, 7)) {
				line = line.substring(7).stripLeading();
			}
			int eq = line.indexOf('=');
			if (eq <= 0) {
				continue;
			}
			String key = line.substring(0, eq).strip();
			String value = stripQuotes(line.substring(eq + 1).stripLeading());
			if (!key.isEmpty()) {
				map.put(key, value);
			}
		}
	}

	private static String stripQuotes(String v) {
		if (v.length() >= 2) {
			char a = v.charAt(0);
			char z = v.charAt(v.length() - 1);
			if ((a == '"' && z == '"') || (a == '\'' && z == '\'')) {
				return v.substring(1, v.length() - 1);
			}
		}
		return v;
	}
}
