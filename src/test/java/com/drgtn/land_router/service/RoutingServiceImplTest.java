package com.drgtn.land_router.service;

import com.drgtn.land_router.client.CountryDataGateway;
import com.drgtn.land_router.engine.RoutingEngine;
import com.drgtn.land_router.engine.RoutingRequest;
import com.drgtn.land_router.exception.NoPathException;
import com.drgtn.land_router.model.domain.Country;
import com.drgtn.land_router.model.dto.RouteResponse;
import com.drgtn.land_router.service.impl.RoutingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoutingServiceImplTest {

	@Mock
	private CountryDataGateway countryDataGateway;

	@Mock
	private RoutingEngine routingEngine;

	@InjectMocks
	private RoutingServiceImpl service;

	@Test
	void validRoute_returnsRouteResponse() {
		Map<String, Country> countries = Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).region("Europe").build(),
				"AUT", Country.builder().cca3("AUT").borders(List.of("CZE")).region("Europe").build()
		);
		when(countryDataGateway.loadCountries()).thenReturn(countries);
		when(routingEngine.findShortestPath(any(RoutingRequest.class), any()))
				.thenReturn(List.of("CZE", "AUT"));

		RouteResponse response = service.findRoute("CZE", "AUT");

		assertThat(response.getRoute()).containsExactly("CZE", "AUT");
	}

	@Test
	void caseInsensitiveInput_normalizedToUpperCase() {
		Map<String, Country> countries = Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).region("Europe").build(),
				"AUT", Country.builder().cca3("AUT").borders(List.of("CZE")).region("Europe").build()
		);
		when(countryDataGateway.loadCountries()).thenReturn(countries);
		when(routingEngine.findShortestPath(any(RoutingRequest.class), any()))
				.thenReturn(List.of("CZE", "AUT"));

		RouteResponse response = service.findRoute("cze", "aut");

		assertThat(response.getRoute()).containsExactly("CZE", "AUT");
	}

	@Test
	void unknownOrigin_throwsNoPath() {
		when(countryDataGateway.loadCountries()).thenReturn(Map.of(
				"AUT", Country.builder().cca3("AUT").region("Europe").build()
		));

		assertThatThrownBy(() -> service.findRoute("XXX", "AUT"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("Unknown origin country XXX");

		verifyNoInteractions(routingEngine);
	}

	@Test
	void unknownDestination_throwsNoPath() {
		when(countryDataGateway.loadCountries()).thenReturn(Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).region("Europe").build()
		));

		assertThatThrownBy(() -> service.findRoute("CZE", "XXX"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("Unknown destination country XXX");

		verifyNoInteractions(routingEngine);
	}

	@Test
	void isolatedOrigin_throwsNoPath() {
		when(countryDataGateway.loadCountries()).thenReturn(Map.of(
				"AUS", Country.builder().cca3("AUS").region("Oceania").build(),
				"NZL", Country.builder().cca3("NZL").borders(List.of("AUS")).region("Oceania").build()
		));

		assertThatThrownBy(() -> service.findRoute("AUS", "NZL"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("Origin AUS is isolated");

		verifyNoInteractions(routingEngine);
	}

	@Test
	void isolatedDestination_throwsNoPath() {
		when(countryDataGateway.loadCountries()).thenReturn(Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).region("Europe").build(),
				"ISL", Country.builder().cca3("ISL").region("Europe").build()
		));

		assertThatThrownBy(() -> service.findRoute("CZE", "ISL"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("Destination ISL is isolated");

		verifyNoInteractions(routingEngine);
	}

	@Test
	void disconnectedRegions_throwsNoPathWithoutCallingEngine() {
		when(countryDataGateway.loadCountries()).thenReturn(Map.of(
				"USA", Country.builder().cca3("USA").borders(List.of("CAN")).region("Americas").build(),
				"DEU", Country.builder().cca3("DEU").borders(List.of("CZE")).region("Europe").build()
		));

		assertThatThrownBy(() -> service.findRoute("USA", "DEU"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("Americas (USA) is not connected with Europe (DEU) by land");

		verifyNoInteractions(routingEngine);
	}

	@Test
	void connectedRegions_delegatesToEngine() {
		Map<String, Country> countries = Map.of(
				"EGY", Country.builder().cca3("EGY").borders(List.of("ISR")).region("Africa").build(),
				"ISR", Country.builder().cca3("ISR").borders(List.of("EGY")).region("Asia").build()
		);
		when(countryDataGateway.loadCountries()).thenReturn(countries);
		when(routingEngine.findShortestPath(any(RoutingRequest.class), any()))
				.thenReturn(List.of("EGY", "ISR"));

		RouteResponse response = service.findRoute("EGY", "ISR");

		assertThat(response.getRoute()).containsExactly("EGY", "ISR");
	}

	@Test
	void unknownRegion_fallsBackToEngine() {
		Map<String, Country> countries = Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).build(),
				"AUT", Country.builder().cca3("AUT").borders(List.of("CZE")).build()
		);
		when(countryDataGateway.loadCountries()).thenReturn(countries);
		when(routingEngine.findShortestPath(any(RoutingRequest.class), any()))
				.thenReturn(List.of("CZE", "AUT"));

		RouteResponse response = service.findRoute("CZE", "AUT");

		assertThat(response.getRoute()).containsExactly("CZE", "AUT");
	}

	@Test
	void engineReturnsEmptyRoute_throwsNoPath() {
		Map<String, Country> countries = Map.of(
				"CZE", Country.builder().cca3("CZE").borders(List.of("AUT")).region("Europe").build(),
				"GBR", Country.builder().cca3("GBR").borders(List.of("IRL")).region("Europe").build()
		);
		when(countryDataGateway.loadCountries()).thenReturn(countries);
		when(routingEngine.findShortestPath(any(RoutingRequest.class), any()))
				.thenReturn(List.of());

		assertThatThrownBy(() -> service.findRoute("CZE", "GBR"))
				.isInstanceOf(NoPathException.class)
				.hasMessage("No land route found from CZE to GBR");
	}
}
