package com.dealerandvehicle.iam.infrastructure.seed;

import com.dealerandvehicle.iam.domain.model.Tenant;
import com.dealerandvehicle.iam.domain.model.TenantLineOfBusiness;
import com.dealerandvehicle.iam.domain.model.TenantOperatingRegion;
import com.dealerandvehicle.iam.domain.model.TenantServicePlan;
import com.dealerandvehicle.iam.domain.model.TenantStatus;

import java.util.List;
import java.util.UUID;

/**
 * Hardcoded tenant rows inserted at startup (idempotent). Registration must send
 * the exact {@code name} for one of these tenants (case-sensitive string match).
 */
public final class SeededTenantDefinitions {

	public static final UUID ACME_MOTORS_EAST_ID = UUID.fromString("11111111-1111-1111-1111-111111111001");
	public static final UUID SUMMIT_AUCTIONS_ID = UUID.fromString("22222222-2222-2222-2222-222222222002");
	public static final UUID HORIZON_FLEET_ID = UUID.fromString("33333333-3333-3333-3333-333333333003");

	/**
	 * The three valid tenant names; clients must use the name string character-for-character.
	 */
	public static final String NAME_ACME_MOTORS_EAST = "Acme Motors East";
	public static final String NAME_SUMMIT_AUTO_AUCTIONS = "Summit Auto Auctions";
	public static final String NAME_HORIZON_FLEET_RENTAL = "Horizon Fleet Rental";

	public static final List<Tenant> ALL = List.of(
			new Tenant(
					ACME_MOTORS_EAST_ID,
					NAME_ACME_MOTORS_EAST,
					TenantStatus.ACTIVE,
					TenantLineOfBusiness.VEHICLE_SALES,
					TenantOperatingRegion.NORTH_AMERICA,
					TenantServicePlan.PROFESSIONAL),
			new Tenant(
					SUMMIT_AUCTIONS_ID,
					NAME_SUMMIT_AUTO_AUCTIONS,
					TenantStatus.ACTIVE,
					TenantLineOfBusiness.AUCTION,
					TenantOperatingRegion.EUROPE,
					TenantServicePlan.ENTERPRISE),
			new Tenant(
					HORIZON_FLEET_ID,
					NAME_HORIZON_FLEET_RENTAL,
					TenantStatus.ACTIVE,
					TenantLineOfBusiness.FLEET_RENTAL,
					TenantOperatingRegion.ASIA_PACIFIC,
					TenantServicePlan.STARTER));

	private SeededTenantDefinitions() {
	}
}
