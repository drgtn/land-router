package com.drgtn.land_router;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.drgtn.land_router.model.dto.ErrorResponse;
import com.drgtn.land_router.model.dto.RouteResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class RoutingIntegrationTest {

	@RegisterExtension
	static WireMockExtension wireMock = WireMockExtension.newInstance()
			.options(wireMockConfig().dynamicPort())
			.build();

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("mledoze.countries.api-endpoint", wireMock::baseUrl);
	}

	@Autowired
	private TestRestTemplate testRestTemplate;

	@Autowired
	private CacheManager cacheManager;

	@BeforeEach
	void setUp() {
		wireMock.resetAll();
		cacheManager.getCache("countries").clear();
		stubCountriesApi();
	}

	@Test
	void happyPath_CzeToIta_returnsRoute() {
		ResponseEntity<RouteResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/CZE/ITA", RouteResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody().getRoute())
				.first().isEqualTo("CZE");
		assertThat(response.getBody().getRoute())
				.last().isEqualTo("ITA");
	}

	@Test
	void sameOriginAndDestination_returnsSingleElement() {
		ResponseEntity<RouteResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/CZE/CZE", RouteResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody().getRoute()).containsExactly("CZE");
	}

	@Test
	void caseInsensitiveInput_returnsRoute() {
		ResponseEntity<RouteResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/cze/ita", RouteResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody().getRoute())
				.first().isEqualTo("CZE");
		assertThat(response.getBody().getRoute())
				.last().isEqualTo("ITA");
	}

	@Test
	void unknownOrigin_returns400() {
		ResponseEntity<ErrorResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/XXX/ITA", ErrorResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody().getMessage()).isEqualTo("Unknown origin country XXX");
	}

	@Test
	void unknownDestination_returns400() {
		ResponseEntity<ErrorResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/CZE/XXX", ErrorResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody().getMessage()).isEqualTo("Unknown destination country XXX");
	}

	@Test
	void isolatedCountry_returns400() {
		ResponseEntity<ErrorResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/AUS/CZE", ErrorResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody().getMessage()).isEqualTo("Origin AUS is isolated");
	}

	@Test
	void disconnectedRegions_returns400() {
		ResponseEntity<ErrorResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/USA/CZE", ErrorResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody().getMessage())
				.isEqualTo("Americas (USA) is not connected with Europe (CZE) by land");
	}

	@Test
	void externalApiDown_returns500() {
		wireMock.resetAll();
		cacheManager.getCache("countries").clear();
		wireMock.stubFor(WireMock.get(urlEqualTo("/master/countries.json"))
				.willReturn(aResponse().withStatus(500)));

		ResponseEntity<ErrorResponse> response = testRestTemplate.getForEntity(
				"/api/v1/routing/CZE/ITA", ErrorResponse.class);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private void stubCountriesApi() {
		wireMock.stubFor(WireMock.get(urlEqualTo("/master/countries.json"))
				.willReturn(aResponse()
						.withStatus(200)
						.withHeader("Content-Type", "text/plain")
						.withBodyFile("countries-stub.json")));
	}
}
