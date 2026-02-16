package com.drgtn.land_router.engine.impl;

import com.drgtn.land_router.engine.RoutingEngine;
import com.drgtn.land_router.engine.RoutingRequest;
import com.drgtn.land_router.model.domain.Country;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class BfsRoutingEngine implements RoutingEngine {

    @Override
    public List<String> findShortestPath(RoutingRequest request,
                                         Map<String, Country> countries) {
        if (request.origin().equals(request.destination())) {
            return List.of(request.origin());
        }
        return exploreBfs(request, countries);
    }

    private List<String> exploreBfs(RoutingRequest request,
                                    Map<String, Country> countries) {
        Map<String, String> parentMap = initializeSearch(request.origin());
        Queue<String> queue = new ArrayDeque<>(List.of(request.origin()));

        while (!queue.isEmpty()) {
            String current = queue.poll();

            for (String neighbor : bordersOf(current, countries)) {
                if (isAlreadyVisited(neighbor, parentMap) || isUnknownCountry(neighbor, countries)) {
                    continue;
                }
                parentMap.put(neighbor, current);
                if (neighbor.equals(request.destination())) {
                    return reconstructPath(parentMap, request.destination());
                }
                queue.add(neighbor);
            }
        }
        return Collections.emptyList();
    }

    private Map<String, String> initializeSearch(String origin) {
        Map<String, String> parentMap = new HashMap<>();
        parentMap.put(origin, null);
        return parentMap;
    }

    private List<String> bordersOf(String countryCode, Map<String, Country> countries) {
        return countries.get(countryCode).getBorders();
    }

    private boolean isAlreadyVisited(String countryCode, Map<String, String> parentMap) {
        return parentMap.containsKey(countryCode);
    }

    private boolean isUnknownCountry(String countryCode, Map<String, Country> countries) {
        return !countries.containsKey(countryCode);
    }

    private List<String> reconstructPath(Map<String, String> parentMap, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;
        while (current != null) {
            path.addFirst(current);
            current = parentMap.get(current);
        }
        return path;
    }
}
