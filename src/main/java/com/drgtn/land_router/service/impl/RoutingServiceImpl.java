package com.drgtn.land_router.service.impl;

import com.drgtn.land_router.client.CountryDataGateway;
import com.drgtn.land_router.engine.RoutingEngine;
import com.drgtn.land_router.engine.RoutingRequest;
import com.drgtn.land_router.exception.NoPathException;
import com.drgtn.land_router.model.domain.Country;
import com.drgtn.land_router.model.domain.Region;
import com.drgtn.land_router.model.dto.RouteResponse;
import com.drgtn.land_router.service.RoutingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoutingServiceImpl implements RoutingService {

	private final CountryDataGateway countryDataGateway;
	private final RoutingEngine routingEngine;

	@Override
	public RouteResponse findRoute(String origin, String destination) {
		String normalizedOrigin = origin.toUpperCase();
		String normalizedDestination = destination.toUpperCase();
		Map<String, Country> countries = countryDataGateway.loadCountries();

		Country originCountry = lookupOrigin(normalizedOrigin, countries);
		Country destinationCountry = lookupDestination(normalizedDestination, countries);

		validateOriginNotIsolated(originCountry);
		validateDestinationNotIsolated(destinationCountry);
		validateRegionConnectivity(originCountry, destinationCountry);

		return buildResponse(computeRoute(normalizedOrigin, normalizedDestination, countries));
	}

	private Country lookupOrigin(String code, Map<String, Country> countries) {
		return Optional.ofNullable(countries.get(code))
				.orElseThrow(() -> new NoPathException(
						String.format("Unknown origin country %s", code)));
	}

	private Country lookupDestination(String code, Map<String, Country> countries) {
		return Optional.ofNullable(countries.get(code))
				.orElseThrow(() -> new NoPathException(
						String.format("Unknown destination country %s", code)));
	}

	private void validateOriginNotIsolated(Country country) {
		if (country.getBorders().isEmpty()) {
			throw new NoPathException(
					String.format("Origin %s is isolated", country.getCca3()));
		}
	}

	private void validateDestinationNotIsolated(Country country) {
		if (country.getBorders().isEmpty()) {
			throw new NoPathException(
					String.format("Destination %s is isolated", country.getCca3()));
		}
	}

	private void validateRegionConnectivity(Country origin, Country destination) {
		Optional<Region> originRegion = origin.getRegionEnum();
		Optional<Region> destinationRegion = destination.getRegionEnum();

		if (originRegion.isPresent() && destinationRegion.isPresent()
				&& !originRegion.get().isLandConnectedTo(destinationRegion.get())) {
			throw new NoPathException(String.format(
					"%s (%s) is not connected with %s (%s) by land",
					originRegion.get().getValue(), origin.getCca3(),
					destinationRegion.get().getValue(), destination.getCca3()));
		}
	}

	private List<String> computeRoute(String origin, String destination, Map<String, Country> countries) {
		RoutingRequest request = new RoutingRequest(origin, destination);
		List<String> route = routingEngine.findShortestPath(request, countries);

		if (route.isEmpty()) {
			throw new NoPathException(
					String.format("No land route found from %s to %s", origin, destination));
		}
		return route;
	}

	private RouteResponse buildResponse(List<String> route) {
		RouteResponse response = new RouteResponse();
		response.setRoute(route);
		return response;
	}
}
