package com.drgtn.land_router.service;

import com.drgtn.land_router.model.dto.RouteResponse;


public interface RoutingService {
    RouteResponse findRoute(String origin, String destination);
}
