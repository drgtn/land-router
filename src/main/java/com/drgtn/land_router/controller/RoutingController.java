package com.drgtn.land_router.controller;

import com.drgtn.land_router.api.RoutingApi;
import com.drgtn.land_router.model.dto.RouteResponse;
import com.drgtn.land_router.service.RoutingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RoutingController implements RoutingApi {

	private final RoutingService routingService;

	@Override
	public ResponseEntity<RouteResponse> getRoute(String origin, String destination) {
		return ResponseEntity.ok(routingService.findRoute(origin, destination));
	}
}
