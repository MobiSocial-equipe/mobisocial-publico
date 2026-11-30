package br.ufc.quixada.arquitetura.mobisocial.ride.dto;

import br.ufc.quixada.arquitetura.mobisocial.ride.model.Route;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO para resposta de consulta/criação de rotas urbanas.
 */
public record RouteResponse(
        UUID id,
        UUID driverId,
        UUID vehicleId,
        String origin,
        String intermediateStops,
        String destination,
        LocalDateTime departureTime,
        int maxSeats,
        int occupiedSeats
) {
    public static RouteResponse fromEntity(Route route) {
        return new RouteResponse(
                route.getId(),
                route.getDriverId(),
                route.getVehicleId(),
                route.getOrigin(),
                route.getIntermediateStops(),
                route.getDestination(),
                route.getDepartureTime(),
                route.getMaxSeats(),
                route.getOccupiedSeats()
        );
    }
}
