package com.drgtn.land_router.model.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;

import java.util.List;
import java.util.Optional;

@Getter
@Builder
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class Country {
	private final String cca3;

	@Builder.Default
	@JsonSetter(nulls = Nulls.SKIP)
	private final List<String> borders = List.of();

	private final String region;

	public Optional<Region> getRegionEnum() {
		return Region.fromString(region);
	}
}
