package br.ufc.quixada.arquitetura.mobisocial.ride.service;

import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import br.ufc.quixada.arquitetura.mobisocial.ride.client.MapsClient;
import br.ufc.quixada.arquitetura.mobisocial.ride.client.UserServiceClient;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.CreateRouteRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RideResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.RouteResponse;
import br.ufc.quixada.arquitetura.mobisocial.ride.dto.ScheduleRideRequest;
import br.ufc.quixada.arquitetura.mobisocial.ride.messaging.RideEventPublisher;
import br.ufc.quixada.arquitetura.mobisocial.ride.model.Ride;
import br.ufc.quixada.arquitetura.mobisocial.ride.model.Route;
import br.ufc.quixada.arquitetura.mobisocial.ride.repository.RideRepository;
import br.ufc.quixada.arquitetura.mobisocial.ride.repository.RouteRepository;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Serviço de Orquestração do container <b>Serviço de Rotas e Corridas</b> (C4 Nível 3, ADR 01).
 * Gerencia a criação de rotas, agendamento de corridas compartilhadas e publicação de eventos no RabbitMQ.
 */
@Service
public class RideService {

    private final RouteRepository routeRepository;
    private final RideRepository rideRepository;
    private final RouteMatchingComponent routeMatchingComponent;
    private final UserServiceClient userServiceClient;
    private final MapsClient mapsClient;
    private final RideEventPublisher rideEventPublisher;

    public RideService(
            RouteRepository routeRepository,
            RideRepository rideRepository,
            RouteMatchingComponent routeMatchingComponent,
            UserServiceClient userServiceClient,
            MapsClient mapsClient,
            RideEventPublisher rideEventPublisher) {
        this.routeRepository = routeRepository;
        this.rideRepository = rideRepository;
        this.routeMatchingComponent = routeMatchingComponent;
        this.userServiceClient = userServiceClient;
        this.mapsClient = mapsClient;
        this.rideEventPublisher = rideEventPublisher;
    }

    /**
     * Valida um token JWT (método auxiliar exigido pelo diagrama C4 Nível 4).
     */
    public boolean validateJwt(String jwt) {
        return jwt != null && !jwt.isBlank();
    }

    /**
     * Cria e persiste uma nova rota urbana no sistema (RF02).
     */
    @Transactional
    public RouteResponse createRoute(CreateRouteRequest request) {
        Route route = new Route(
                UUID.randomUUID(),
                request.driverId(),
                request.vehicleId(),
                request.origin(),
                request.intermediateStops(),
                request.destination(),
                request.departureTime(),
                request.maxSeats(),
                0
        );
        Route saved = routeRepository.save(route);
        return RouteResponse.fromEntity(saved);
    }

    /**
     * Realiza o agendamento de uma corrida compartilhada via REST (POST /api/rides),
     * valida assentos, salva com status AGUARDANDO_PAGAMENTO e publica o evento no RabbitMQ (RF03, ADR 02).
     */
    @Transactional
    public RideResponse scheduleRide(ScheduleRideRequest request, String jwt) {
        // 1. Validação de JWT
        if (!validateJwt(jwt)) {
            throw new IllegalArgumentException("Token JWT ausente ou inválido.");
        }

        // 2. Busca a rota solicitada
        Route route = routeRepository.findById(request.routeId())
                .orElseThrow(() -> new IllegalArgumentException("Rota não encontrada com o ID: " + request.routeId()));

        // 3. Aloca o passageiro na rota e atualiza assentos ocupados
        routeMatchingComponent.allocatePassenger(route);
        routeRepository.save(route);

        // 4. Consulta o perfil tarifário no Serviço de Usuários (HTTP/REST)
        TariffProfile tariffProfile = userServiceClient.getTariffProfile(request.passengerId(), jwt);

        // 5. Consulta a distância da rota na API de Mapas
        BigDecimal distanceKm = mapsClient.calculateRouteDistance(route.getOrigin(), route.getDestination());

        // 6. Instancia e persiste a nova corrida com status AGUARDANDO_PAGAMENTO
        Ride ride = new Ride(
                UUID.randomUUID(),
                request.passengerId(),
                route.getId(),
                request.sharedRide(),
                request.paymentMethod(),
                "AGUARDANDO_PAGAMENTO",
                LocalDateTime.now()
        );
        Ride savedRide = rideRepository.save(ride);

        // 7. Constrói e publica o evento RideScheduledEvent na fila payments.process do RabbitMQ
        RideScheduledEvent event = RideScheduledEvent.of(
                savedRide.getId(),
                route.getId(),
                savedRide.getPassengerId(),
                tariffProfile,
                savedRide.isSharedRide(),
                route.getOccupiedSeats(),
                savedRide.getPaymentMethod(),
                distanceKm
        );
        rideEventPublisher.publishRideScheduled(event);

        // 8. Retorna o DTO de resposta
        return RideResponse.fromEntity(savedRide);
    }

    /**
     * Consulta o status de um agendamento de corrida.
     */
    @Transactional(readOnly = true)
    public RideResponse getRideStatus(UUID rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new IllegalArgumentException("Corrida não encontrada com o ID: " + rideId));
        return RideResponse.fromEntity(ride);
    }

    /**
     * Consulta os detalhes de uma rota específica.
     */
    @Transactional(readOnly = true)
    public RouteResponse getRoute(UUID routeId) {
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Rota não encontrada com o ID: " + routeId));
        return RouteResponse.fromEntity(route);
    }

    /**
     * Lista rotas disponíveis filtrando por origem e destino.
     */
    @Transactional(readOnly = true)
    public List<RouteResponse> listRoutes(String origin, String destination) {
        List<Route> routes = routeRepository.findAvailableRoutes(origin, destination);
        return routes.stream()
                .map(RouteResponse::fromEntity)
                .toList();
    }
}
