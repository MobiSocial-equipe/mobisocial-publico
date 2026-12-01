package br.ufc.quixada.arquitetura.mobisocial.ride.controller;

import br.ufc.quixada.arquitetura.mobisocial.ride.dto.CreateRouteRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RouteResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controladora REST para gestão de rotas urbanas ({@code /api/{version}/routes}, RF02, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/{version}/routes")
@Tag(name = "Rotas Urbanas", description = "Endpoints para criação e consulta de rotas urbanas e assentos disponíveis")
@SecurityRequirement(name = "bearerAuth")
public class RouteController {

    private final RideService rideService;

    public RouteController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * Endpoint REST para cadastro de rotas urbanas ({@code POST /api/v1/routes}).
     */
    @PostMapping(version = "1.0")
    @Operation(
            summary = "Cadastrar nova rota urbana (v1)",
            description = "Registra uma rota urbana planejada com origem, paradas intermediárias, destino, horário de saída e capacidade de assentos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rota criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content)
    })
    public ResponseEntity<RouteResponse> createRoute(@Valid @RequestBody CreateRouteRequest request) {
        RouteResponse response = rideService.createRoute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint REST para consulta de rota específica ({@code GET /api/v1/routes/{routeId}}).
     */
    @GetMapping(path = "/{routeId}", version = "1.0")
    @Operation(
            summary = "Buscar rota por ID (v1)",
            description = "Retorna os detalhes de uma rota urbana específica utilizando o seu UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rota encontrada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Rota não encontrada na base de dados", content = @Content)
    })
    public ResponseEntity<RouteResponse> getRoute(
            @Parameter(description = "UUID da rota") @PathVariable UUID routeId) {
        RouteResponse response = rideService.getRoute(routeId);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint REST para listagem de rotas disponíveis com assentos vagos ({@code GET /api/v1/routes}).
     */
    @GetMapping(version = "1.0")
    @Operation(
            summary = "Listar rotas disponíveis (v1)",
            description = "Retorna todas as rotas com assentos vagos, permitindo filtro opcional por origem e destino.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de rotas disponíveis retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content)
    })
    public ResponseEntity<List<RouteResponse>> listRoutes(
            @Parameter(description = "Ponto de origem da rota (opcional)")
            @RequestParam(required = false) String origin,
            @Parameter(description = "Ponto de destino da rota (opcional)")
            @RequestParam(required = false) String destination) {
        List<RouteResponse> response = rideService.listRoutes(origin, destination);
        return ResponseEntity.ok(response);
    }
}
