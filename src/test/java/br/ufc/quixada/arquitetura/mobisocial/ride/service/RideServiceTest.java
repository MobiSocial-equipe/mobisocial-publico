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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private RideRepository rideRepository;

    @Mock
    private RouteMatchingComponent routeMatchingComponent;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private MapsClient mapsClient;

    @Mock
    private RideEventPublisher rideEventPublisher;

    @Mock
    private JwtDecoder jwtDecoder;

    @InjectMocks
    private RideService rideService;

    private Route sampleRoute;
    private UUID routeId;
    private UUID passengerId;

    @BeforeEach
    void setUp() {
        routeId = UUID.randomUUID();
        passengerId = UUID.randomUUID();
        sampleRoute = new Route(
                routeId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Campus Quixadá",
                "Centro",
                "Rodoviária",
                LocalDateTime.now().plusHours(2),
                4,
                1
        );
    }

    @Test
    @DisplayName("Deve agendar corrida com sucesso, validar JWT, incrementar assento e publicar evento em payments.process")
    void shouldScheduleRideSuccessfully() {
        ScheduleRideRequest request = new ScheduleRideRequest(
                passengerId,
                routeId,
                true,
                "PIX"
        );

        when(jwtDecoder.decode("jwt-token-valido")).thenReturn(org.mockito.Mockito.mock(Jwt.class));
        when(routeRepository.findById(routeId)).thenReturn(Optional.of(sampleRoute));
        when(userServiceClient.getTariffProfile(eq(passengerId), any())).thenReturn(TariffProfile.STUDENT);
        when(mapsClient.calculateRouteDistance("Campus Quixadá", "Rodoviária")).thenReturn(BigDecimal.valueOf(12.5));
        when(rideRepository.save(any(Ride.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RideResponse response = rideService.scheduleRide(request, "Bearer jwt-token-valido");

        assertNotNull(response);
        assertEquals(passengerId, response.passengerId());
        assertEquals(routeId, response.routeId());
        assertEquals("AGUARDANDO_PAGAMENTO", response.status());
        assertEquals("PIX", response.paymentMethod());

        verify(routeMatchingComponent).allocatePassenger(sampleRoute);
        verify(routeRepository).save(sampleRoute);

        ArgumentCaptor<RideScheduledEvent> eventCaptor = ArgumentCaptor.forClass(RideScheduledEvent.class);
        verify(rideEventPublisher).publishRideScheduled(eventCaptor.capture());

        RideScheduledEvent publishedEvent = eventCaptor.getValue();
        assertEquals(routeId, publishedEvent.routeId());
        assertEquals(passengerId, publishedEvent.passengerId());
        assertEquals(TariffProfile.STUDENT, publishedEvent.tariffProfile());
        assertEquals(BigDecimal.valueOf(12.5), publishedEvent.distanceKm());
    }

    @Test
    @DisplayName("Deve lançar ResponseStatusException quando o token JWT for ausente ou inválido")
    void shouldThrowExceptionWhenJwtInvalid() {
        ScheduleRideRequest request = new ScheduleRideRequest(
                passengerId,
                routeId,
                true,
                "PIX"
        );

        assertThrows(ResponseStatusException.class, () -> rideService.scheduleRide(request, ""));
        assertThrows(ResponseStatusException.class, () -> rideService.scheduleRide(request, null));
    }

    @Test
    @DisplayName("Deve lançar ResponseStatusException quando a rota não for encontrada")
    void shouldThrowExceptionWhenRouteNotFound() {
        UUID invalidRouteId = UUID.randomUUID();
        ScheduleRideRequest request = new ScheduleRideRequest(
                passengerId,
                invalidRouteId,
                true,
                "PIX"
        );

        when(jwtDecoder.decode("token")).thenReturn(org.mockito.Mockito.mock(Jwt.class));
        when(routeRepository.findById(invalidRouteId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> rideService.scheduleRide(request, "Bearer token"));
    }

    @Test
    @DisplayName("Deve lançar ResponseStatusException quando o token JWT falhar na decodificação")
    void shouldThrowExceptionWhenJwtDecodeFails() {
        ScheduleRideRequest request = new ScheduleRideRequest(
                passengerId,
                routeId,
                true,
                "PIX"
        );

        when(jwtDecoder.decode("token-invalido")).thenThrow(new JwtException("Assinatura inválida"));

        assertThrows(ResponseStatusException.class, () -> rideService.scheduleRide(request, "Bearer token-invalido"));
    }

    @Test
    @DisplayName("Deve criar rota urbana com sucesso")
    void shouldCreateRouteSuccessfully() {
        CreateRouteRequest request = new CreateRouteRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Origem",
                "Parada",
                "Destino",
                LocalDateTime.now().plusDays(1),
                3
        );

        when(routeRepository.save(any(Route.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RouteResponse response = rideService.createRoute(request);

        assertNotNull(response);
        assertEquals("Origem", response.origin());
        assertEquals("Destino", response.destination());
        assertEquals(3, response.maxSeats());
        assertEquals(0, response.occupiedSeats());
    }
}
