package br.ufc.quixada.arquitetura.mobisocial.ride.controller;

import br.ufc.quixada.arquitetura.mobisocial.ride.dto.CreateRouteRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RouteResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.service.RideService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Controladora REST para gestão de rotas urbanas ({@code /api/routes}, RF02, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final RideService rideService;

    public RouteController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * Endpoint REST para cadastro de rotas urbanas ({@code POST /api/routes}).
     */
    @PostMapping
    public ResponseEntity<RouteResponse> createRoute(@Valid @RequestBody CreateRouteRequest request) {
        RouteResponse response = rideService.createRoute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint REST para consulta de rota específica ({@code GET /api/routes/{routeId}}).
     */
    @GetMapping("/{routeId}")
    public ResponseEntity<RouteResponse> getRoute(@PathVariable UUID routeId) {
        RouteResponse response = rideService.getRoute(routeId);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint REST para listagem de rotas disponíveis com assentos vagos ({@code GET /api/routes}).
     */
    @GetMapping
    public ResponseEntity<List<RouteResponse>> listRoutes(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        List<RouteResponse> response = rideService.listRoutes(origin, destination);
        return ResponseEntity.ok(response);
    }
}
