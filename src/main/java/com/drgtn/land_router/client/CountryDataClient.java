package com.drgtn.land_router.client;

import com.drgtn.land_router.model.domain.Country;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(
        name = "country-data",
        url = "${mledoze.countries.api-endpoint}"
)
public interface CountryDataClient {

    @GetMapping(path = "/master/countries.json", consumes = "text/plain")
    List<Country> fetchCountries();
}
