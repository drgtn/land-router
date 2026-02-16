package com.drgtn.land_router.engine;

import com.drgtn.land_router.engine.impl.BfsRoutingEngine;
import com.drgtn.land_router.model.domain.Country;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BfsRoutingEngineTest {

	private BfsRoutingEngine engine;
	private Map<String, Country> countries;

	@BeforeEach
	void setUp() {
		engine = new BfsRoutingEngine();
		countries = new HashMap<>();
	}

	@Test
	void sameOriginAndDestination_returnsSingleElementPath() {
		countries.put("CZE", Country.builder().cca3("CZE").build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "CZE"), countries);

		assertThat(route).containsExactly("CZE");
	}

	@Test
	void directNeighbors_returnsTwoElementPath() {
		countries.put("CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).build());
		countries.put("AUT", Country.builder().cca3("AUT").borders(List.of("CZE")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "AUT"), countries);

		assertThat(route).containsExactly("CZE", "AUT");
	}

	@Test
	void multipleHops_returnsCompletePath() {
		countries.put("CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).build());
		countries.put("AUT", Country.builder().cca3("AUT").borders(List.of("CZE", "ITA")).build());
		countries.put("ITA", Country.builder().cca3("ITA").borders(List.of("AUT")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "ITA"), countries);

		assertThat(route).containsExactly("CZE", "AUT", "ITA");
	}

	@Test
	void multiplePaths_returnsShortestPath() {
		countries.put("CZE", Country.builder().cca3("CZE").borders(List.of("DEU", "AUT")).build());
		countries.put("DEU", Country.builder().cca3("DEU").borders(List.of("CZE", "ITA")).build());
		countries.put("AUT", Country.builder().cca3("AUT").borders(List.of("CZE", "ITA")).build());
		countries.put("ITA", Country.builder().cca3("ITA").borders(List.of("DEU", "AUT")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "ITA"), countries);

		assertThat(route).hasSize(3)
				.startsWith("CZE")
				.endsWith("ITA");
	}

	@Test
	void shortcutExists_prefersShortcut() {
		countries.put("A", Country.builder().cca3("A").borders(List.of("B", "D")).build());
		countries.put("B", Country.builder().cca3("B").borders(List.of("A", "C")).build());
		countries.put("C", Country.builder().cca3("C").borders(List.of("B", "D")).build());
		countries.put("D", Country.builder().cca3("D").borders(List.of("A", "C")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("A", "D"), countries);

		assertThat(route).containsExactly("A", "D");
	}

	@Test
	void disconnectedGraph_returnsEmptyList() {
		countries.put("CZE", Country.builder().cca3("CZE").build());
		countries.put("AUS", Country.builder().cca3("AUS").build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "AUS"), countries);

		assertThat(route).isEmpty();
	}

	@Test
	void countriesWithEmptyBorders_returnsEmptyList() {
		countries.put("CZE", Country.builder().cca3("CZE").build());
		countries.put("AUT", Country.builder().cca3("AUT").build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "AUT"), countries);

		assertThat(route).isEmpty();
	}

	@Test
	void borderReferencesUnknownCountry_skipsGracefully() {
		countries.put("CZE", Country.builder().cca3("CZE").borders(List.of("FAKE", "AUT")).build());
		countries.put("AUT", Country.builder().cca3("AUT").borders(List.of("CZE")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("CZE", "AUT"), countries);

		assertThat(route).containsExactly("CZE", "AUT");
	}

	@Test
	void complexGraph_findsShortestRoute() {
		countries.put("DEU", Country.builder().cca3("DEU").borders(List.of("CZE", "AUT")).build());
		countries.put("CZE", Country.builder().cca3("CZE").borders(List.of("DEU", "SVK", "AUT")).build());
		countries.put("AUT", Country.builder().cca3("AUT").borders(List.of("DEU", "CZE", "SVK", "HUN")).build());
		countries.put("SVK", Country.builder().cca3("SVK").borders(List.of("CZE", "AUT", "HUN")).build());
		countries.put("HUN", Country.builder().cca3("HUN").borders(List.of("AUT", "SVK", "ROU")).build());
		countries.put("ROU", Country.builder().cca3("ROU").borders(List.of("HUN")).build());

		List<String> route = engine.findShortestPath(new RoutingRequest("DEU", "ROU"), countries);

		assertThat(route).hasSize(4)
				.startsWith("DEU")
				.endsWith("ROU");
	}

	@Test
	void largeLinearChain_findsPath() {
		for (int i = 0; i < 100; i++) {
			List<String> borders = new ArrayList<>();
			if (i > 0) borders.add("C" + (i - 1));
			if (i < 99) borders.add("C" + (i + 1));
			countries.put("C" + i, Country.builder().cca3("C" + i).borders(borders).build());
		}

		List<String> route = engine.findShortestPath(new RoutingRequest("C0", "C99"), countries);

		assertThat(route).hasSize(100)
				.startsWith("C0")
				.endsWith("C99");
	}
}
