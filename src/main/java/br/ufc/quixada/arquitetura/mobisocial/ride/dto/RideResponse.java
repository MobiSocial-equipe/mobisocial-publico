package br.ufc.quixada.arquitetura.mobisocial.ride.dto;

import br.ufc.quixada.arquitetura.mobisocial.ride.model.Ride;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO para resposta do agendamento de corrida.
 */
public record RideResponse(
        UUID id,
        UUID passengerId,
        UUID routeId,
        boolean sharedRide,
        String paymentMethod,
        String status,
        LocalDateTime createdAt
) {
    public static RideResponse fromEntity(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getPassengerId(),
                ride.getRouteId(),
                ride.isSharedRide(),
                ride.getPaymentMethod(),
                ride.getStatus(),
                ride.getCreatedAt()
        );
    }
}
