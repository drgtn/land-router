package com.drgtn.land_router.model.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

@Getter
@RequiredArgsConstructor
public enum Region {
	AFRICA("Africa"),
	AMERICAS("Americas"),
	ANTARCTIC("Antarctic"),
	ASIA("Asia"),
	EUROPE("Europe"),
	OCEANIA("Oceania");

	private static final Set<Region> AFRO_EURASIA = Set.of(AFRICA, ASIA, EUROPE);

	private final String value;

	public boolean isLandConnectedTo(Region other) {
		return this == other || (AFRO_EURASIA.contains(this) && AFRO_EURASIA.contains(other));
	}

	public static Optional<Region> fromString(String value) {
		return Arrays.stream(values())
				.filter(region -> region.value.equalsIgnoreCase(value))
				.findFirst();
	}
}
