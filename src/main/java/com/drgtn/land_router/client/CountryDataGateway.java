package com.drgtn.land_router.client;

import com.drgtn.land_router.model.domain.Country;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CountryDataGateway {
    private final CountryDataClient countryDataClient;

    @Cacheable("countries")
    public Map<String, Country> loadCountries() {
        List<Country> countries = countryDataClient.fetchCountries();
        return countries.stream()
                .collect(Collectors.toMap(Country::getCca3, Function.identity()));
    }
}
