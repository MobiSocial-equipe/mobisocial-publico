package br.ufc.quixada.arquitetura.mobisocial.ride.service;

import br.ufc.quixada.arquitetura.mobisocial.ride.model.Route;
import br.ufc.quixada.arquitetura.mobisocial.ride.repository.RouteRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Componente responsável pelo pareamento de rotas compartilhadas e validação de capacidade de assentos (C4 Nível 3).
 */
@Component
public class RouteMatchingComponent {

    private final RouteRepository routeRepository;

    public RouteMatchingComponent(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    /**
     * Verifica se a rota possui assentos vagos disponíveis.
     */
    public boolean hasAvailableSeats(Route route) {
        if (route == null) {
            return false;
        }
        return route.getOccupiedSeats() < route.getMaxSeats();
    }

    /**
     * Valida e incrementa a ocupação de assentos na rota para carpooling (corrida compartilhada).
     */
    public void allocatePassenger(Route route) {
        if (!hasAvailableSeats(route)) {
            throw new IllegalStateException("A rota informada não possui assentos disponíveis para esta corrida.");
        }
        route.setOccupiedSeats(route.getOccupiedSeats() + 1);
    }

    /**
     * Busca rotas compatíveis com origem e destino informados que possuam assentos livres.
     */
    public List<Route> findCompatibleRoutes(String origin, String destination) {
        List<Route> routes = routeRepository.findByOriginAndDestination(origin, destination);
        return routes.stream()
                .filter(this::hasAvailableSeats)
                .toList();
    }
}
