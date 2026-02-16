package com.drgtn.land_router.model.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegionTest {

	@Test
	void fromString_parsesAllRegions() {
		assertThat(Region.fromString("Africa")).contains(Region.AFRICA);
		assertThat(Region.fromString("Americas")).contains(Region.AMERICAS);
		assertThat(Region.fromString("Antarctic")).contains(Region.ANTARCTIC);
		assertThat(Region.fromString("Asia")).contains(Region.ASIA);
		assertThat(Region.fromString("Europe")).contains(Region.EUROPE);
		assertThat(Region.fromString("Oceania")).contains(Region.OCEANIA);
	}

	@Test
	void fromString_isCaseInsensitive() {
		assertThat(Region.fromString("africa")).contains(Region.AFRICA);
		assertThat(Region.fromString("AMERICAS")).contains(Region.AMERICAS);
	}

	@Test
	void fromString_returnsEmptyForNull() {
		assertThat(Region.fromString(null)).isEmpty();
	}

	@Test
	void fromString_returnsEmptyForInvalidValue() {
		assertThat(Region.fromString("InvalidRegion")).isEmpty();
	}

	@Test
	void sameRegion_isAlwaysConnected() {
		for (Region region : Region.values()) {
			assertThat(region.isLandConnectedTo(region))
					.as("%s should be connected to itself", region)
					.isTrue();
		}
	}

	@Test
	void afroEurasia_isConnected() {
		assertThat(Region.AFRICA.isLandConnectedTo(Region.ASIA)).isTrue();
		assertThat(Region.ASIA.isLandConnectedTo(Region.AFRICA)).isTrue();
		assertThat(Region.AFRICA.isLandConnectedTo(Region.EUROPE)).isTrue();
		assertThat(Region.EUROPE.isLandConnectedTo(Region.AFRICA)).isTrue();
		assertThat(Region.ASIA.isLandConnectedTo(Region.EUROPE)).isTrue();
		assertThat(Region.EUROPE.isLandConnectedTo(Region.ASIA)).isTrue();
	}

	@Test
	void americas_isIsolated() {
		assertThat(Region.AMERICAS.isLandConnectedTo(Region.AFRICA)).isFalse();
		assertThat(Region.AMERICAS.isLandConnectedTo(Region.ASIA)).isFalse();
		assertThat(Region.AMERICAS.isLandConnectedTo(Region.EUROPE)).isFalse();
		assertThat(Region.AMERICAS.isLandConnectedTo(Region.OCEANIA)).isFalse();
		assertThat(Region.AMERICAS.isLandConnectedTo(Region.ANTARCTIC)).isFalse();
	}

	@Test
	void oceania_isIsolated() {
		assertThat(Region.OCEANIA.isLandConnectedTo(Region.AFRICA)).isFalse();
		assertThat(Region.OCEANIA.isLandConnectedTo(Region.ASIA)).isFalse();
		assertThat(Region.OCEANIA.isLandConnectedTo(Region.EUROPE)).isFalse();
		assertThat(Region.OCEANIA.isLandConnectedTo(Region.AMERICAS)).isFalse();
		assertThat(Region.OCEANIA.isLandConnectedTo(Region.ANTARCTIC)).isFalse();
	}

	@Test
	void antarctic_isIsolated() {
		assertThat(Region.ANTARCTIC.isLandConnectedTo(Region.AFRICA)).isFalse();
		assertThat(Region.ANTARCTIC.isLandConnectedTo(Region.ASIA)).isFalse();
		assertThat(Region.ANTARCTIC.isLandConnectedTo(Region.EUROPE)).isFalse();
		assertThat(Region.ANTARCTIC.isLandConnectedTo(Region.AMERICAS)).isFalse();
		assertThat(Region.ANTARCTIC.isLandConnectedTo(Region.OCEANIA)).isFalse();
	}

	@Test
	void connectivity_isSymmetric() {
		for (Region r1 : Region.values()) {
			for (Region r2 : Region.values()) {
				assertThat(r1.isLandConnectedTo(r2))
						.as("Connectivity between %s and %s should be symmetric", r1, r2)
						.isEqualTo(r2.isLandConnectedTo(r1));
			}
		}
	}
}
