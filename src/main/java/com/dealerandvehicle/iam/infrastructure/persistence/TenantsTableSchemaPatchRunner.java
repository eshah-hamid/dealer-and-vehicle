package com.dealerandvehicle.iam.infrastructure.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * <p>Legacy H2 file DBs may have a {@code tenants} row created before enum columns
 * existed. Hibernate {@code ddl-auto=update} does not always add new columns, which
 * causes "column ... LINE_OF_BUSINESS not found" at query time. This idempotent
 * patch runs before any other {@link CommandLineRunner} (e.g. data seed) and
 * {@code ALTER TABLE}s the missing pieces.</p>
 * <p>Safe to skip: if the table or columns do not need patching, most statements are
 * no-ops or guarded by checks.</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantsTableSchemaPatchRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(TenantsTableSchemaPatchRunner.class);

	private final JdbcTemplate jdbc;

	public TenantsTableSchemaPatchRunner(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public void run(String... args) {
		try {
			if (!tenantsTableExists()) {
				return;
			}
			boolean added = false;
			if (columnMissing("tenants", "line_of_business")) {
				jdbc.execute("ALTER TABLE tenants ADD COLUMN line_of_business VARCHAR(64)");
				added = true;
			}
			if (columnMissing("tenants", "operating_region")) {
				jdbc.execute("ALTER TABLE tenants ADD COLUMN operating_region VARCHAR(64)");
				added = true;
			}
			if (columnMissing("tenants", "service_plan")) {
				jdbc.execute("ALTER TABLE tenants ADD COLUMN service_plan VARCHAR(64)");
				added = true;
			}
			if (added) {
				jdbc.update("UPDATE tenants SET line_of_business = 'VEHICLE_SALES' WHERE line_of_business IS NULL");
				jdbc.update("UPDATE tenants SET operating_region = 'NORTH_AMERICA' WHERE operating_region IS NULL");
				jdbc.update("UPDATE tenants SET service_plan = 'PROFESSIONAL' WHERE service_plan IS NULL");
				log.info("Patched {} table: added tenant enum columns and backfilled null rows", "tenants");
			}
		} catch (Exception e) {
			log.debug("Tenants table schema patch skipped: {}", e.getMessage());
		}
	}

	private boolean tenantsTableExists() {
		Integer n = jdbc.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
						+ "WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC' AND UPPER(TABLE_NAME) = 'TENANTS'",
				Integer.class);
		return n != null && n > 0;
	}

	private boolean columnMissing(String table, String column) {
		Integer n = jdbc.queryForObject(
				"SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
						+ "WHERE UPPER(TABLE_SCHEMA) = 'PUBLIC' AND UPPER(TABLE_NAME) = UPPER(?) AND UPPER(COLUMN_NAME) = UPPER(?)",
				Integer.class,
				table,
				column);
		return n == null || n == 0;
	}
}
