package com.drgtn.land_router.engine;

import com.drgtn.land_router.model.domain.Country;

import java.util.List;
import java.util.Map;

public interface RoutingEngine {
	List<String> findShortestPath(RoutingRequest request, Map<String, Country> countries);
}
