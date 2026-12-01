package br.ufc.quixada.arquitetura.mobisocial.ride.controller;

import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RideResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.ScheduleRideRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controladora REST para agendamento de corridas e status ({@code /api/{version}/rides}, RF03, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/{version}/rides")
@Tag(name = "Corridas", description = "Endpoints para agendamento de corridas compartilhadas e consulta de status")
@SecurityRequirement(name = "bearerAuth")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * Endpoint REST para agendamento de corrida compartilhada ({@code POST /api/v1/rides}).
     * Valida JWT, consulta perfil no Serviço de Usuários, aloca assento e publica evento em payments.process.
     */
    @PostMapping(version = "1.0")
    @Operation(
            summary = "Agendar corrida compartilhada (v1)",
            description = "Valida o token JWT, consulta o perfil tarifário no Serviço de Usuários, aloca assento na rota, salva a corrida como AGUARDANDO_PAGAMENTO e publica RideScheduledEvent na fila payments.process.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Corrida agendada com sucesso e evento publicado na fila"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos", content = @Content),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente, inválido ou expirado", content = @Content),
            @ApiResponse(responseCode = "403", description = "Passageiro não autorizado para o token JWT informado", content = @Content),
            @ApiResponse(responseCode = "404", description = "Rota ou passageiro não encontrado", content = @Content),
            @ApiResponse(responseCode = "409", description = "A rota informada não possui assentos disponíveis", content = @Content)
    })
    public ResponseEntity<RideResponse> scheduleRide(
            @Valid @RequestBody ScheduleRideRequest request,
            @Parameter(hidden = true) @RequestHeader(value = "Authorization", required = false) String authHeader) {
        RideResponse response = rideService.scheduleRide(request, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint REST para consulta de status de corrida ({@code GET /api/v1/rides/{rideId}}).
     */
    @GetMapping(path = "/{rideId}", version = "1.0")
    @Operation(
            summary = "Consultar status da corrida por ID (v1)",
            description = "Retorna os dados e o status atual de uma corrida agendada a partir do seu UUID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Corrida encontrada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token JWT ausente ou inválido", content = @Content),
            @ApiResponse(responseCode = "404", description = "Corrida não encontrada na base de dados", content = @Content)
    })
    public ResponseEntity<RideResponse> getRideStatus(
            @Parameter(description = "UUID da corrida") @PathVariable UUID rideId) {
        RideResponse response = rideService.getRideStatus(rideId);
        return ResponseEntity.ok(response);
    }
}
