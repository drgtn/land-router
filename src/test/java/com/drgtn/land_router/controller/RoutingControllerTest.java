package com.drgtn.land_router.controller;

import com.drgtn.land_router.exception.GlobalExceptionHandler;
import com.drgtn.land_router.exception.NoPathException;
import com.drgtn.land_router.model.dto.RouteResponse;
import com.drgtn.land_router.service.RoutingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {RoutingController.class, GlobalExceptionHandler.class})
class RoutingControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RoutingService routingService;

	@MockitoBean
	private CacheManager cacheManager;

	@Test
	void validRoute_returns200WithRoute() throws Exception {
		RouteResponse response = new RouteResponse();
		response.setRoute(List.of("CZE", "AUT", "ITA"));
		when(routingService.findRoute("CZE", "ITA")).thenReturn(response);

		mockMvc.perform(get("/api/v1/routing/CZE/ITA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.route[0]").value("CZE"))
				.andExpect(jsonPath("$.route[1]").value("AUT"))
				.andExpect(jsonPath("$.route[2]").value("ITA"));
	}

	@Test
	void unknownCountry_returns400() throws Exception {
		when(routingService.findRoute("XXX", "ITA"))
				.thenThrow(new NoPathException("Unknown origin country XXX"));

		mockMvc.perform(get("/api/v1/routing/XXX/ITA"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
				.andExpect(jsonPath("$.message").value("Unknown origin country XXX"))
				.andExpect(jsonPath("$.path").value("/api/v1/routing/XXX/ITA"));
	}

	@Test
	void noLandRoute_returns400() throws Exception {
		when(routingService.findRoute("USA", "AUS"))
				.thenThrow(new NoPathException("Americas (USA) is not connected with Oceania (AUS) by land"));

		mockMvc.perform(get("/api/v1/routing/USA/AUS"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
				.andExpect(jsonPath("$.message").value("Americas (USA) is not connected with Oceania (AUS) by land"));
	}

	@Test
	void unexpectedException_returns500() throws Exception {
		when(routingService.findRoute("CZE", "ITA"))
				.thenThrow(new RuntimeException("connection refused"));

		mockMvc.perform(get("/api/v1/routing/CZE/ITA"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.status").value(HttpStatus.INTERNAL_SERVER_ERROR.value()));
	}
}
