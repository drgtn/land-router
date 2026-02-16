package com.drgtn.land_router.client;

import com.drgtn.land_router.model.domain.Country;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CountryDataGatewayTest {

	@Mock
	private CountryDataClient countryDataClient;

	@InjectMocks
	private CountryDataGateway countryDataGateway;

	@Test
	void loadCountries_returnsMapKeyedByCca3() {
		when(countryDataClient.fetchCountries()).thenReturn(List.of(
				Country.builder().cca3("CZE").borders(List.of("AUT", "DEU")).region("Europe").build(),
				Country.builder().cca3("AUT").borders(List.of("CZE", "ITA")).region("Europe").build()
		));

		Map<String, Country> result = countryDataGateway.loadCountries();

		assertThat(result).hasSize(2)
				.containsKeys("CZE", "AUT");
		assertThat(result.get("CZE").getBorders()).containsExactly("AUT", "DEU");
	}

	@Test
	void loadCountries_emptyList_returnsEmptyMap() {
		when(countryDataClient.fetchCountries()).thenReturn(List.of());

		Map<String, Country> result = countryDataGateway.loadCountries();

		assertThat(result).isEmpty();
	}
}
