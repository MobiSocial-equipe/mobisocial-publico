package br.ufc.quixada.arquitetura.mobisocial.ride.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * DTO para solicitação de agendamento de corrida via {@code POST /api/rides} (RF03).
 */
public record ScheduleRideRequest(
        @NotNull(message = "O ID do passageiro é obrigatório")
        UUID passengerId,

        @NotNull(message = "O ID da rota é obrigatório")
        UUID routeId,

        boolean sharedRide,

        @NotBlank(message = "O método de pagamento é obrigatório")
        String paymentMethod
) {
}
