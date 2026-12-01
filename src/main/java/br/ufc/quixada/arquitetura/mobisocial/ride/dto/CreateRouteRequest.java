package br.ufc.quixada.arquitetura.mobisocial.ride.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO para criação de rotas urbanas via {@code POST /api/routes} (RF02).
 */
public record CreateRouteRequest(
        @NotNull(message = "O ID do motorista é obrigatório")
        UUID driverId,

        @NotNull(message = "O ID do veículo é obrigatório")
        UUID vehicleId,

        @NotBlank(message = "A origem é obrigatória")
        String origin,

        String intermediateStops,

        @NotBlank(message = "O destino é obrigatório")
        String destination,

        @NotNull(message = "O horário de saída é obrigatório")
        LocalDateTime departureTime,

        @Min(value = 1, message = "A capacidade mínima é de 1 assento")
        int maxSeats
) {
}
