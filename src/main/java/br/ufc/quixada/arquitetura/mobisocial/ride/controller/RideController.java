package br.ufc.quixada.arquitetura.mobisocial.ride.controller;

import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RideResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.ScheduleRideRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.service.RideService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Controladora REST para agendamento de corridas e status ({@code /api/rides}, RF03, C4 Nível 3).
 */
@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * Endpoint REST para agendamento de corrida compartilhada ({@code POST /api/rides}).
     * Valida JWT, consulta perfil no Serviço de Usuários, aloca assento e publica evento em payments.process.
     */
    @PostMapping
    public ResponseEntity<RideResponse> scheduleRide(
            @Valid @RequestBody ScheduleRideRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        RideResponse response = rideService.scheduleRide(request, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint REST para consulta de status de corrida ({@code GET /api/rides/{rideId}}).
     */
    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponse> getRideStatus(@PathVariable UUID rideId) {
        RideResponse response = rideService.getRideStatus(rideId);
        return ResponseEntity.ok(response);
    }
}
