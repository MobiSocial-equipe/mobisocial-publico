package br.ufc.quixada.arquitetura.mobisocial.ride.repository;

import br.ufc.quixada.arquitetura.mobisocial.ride.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositório JPA para a entidade {@link Route} no schema {@code rides} (C4 Nível 3).
 */
@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {

    List<Route> findByOriginAndDestination(String origin, String destination);

    @Query("SELECT r FROM Route r WHERE r.occupiedSeats < r.maxSeats AND " +
           "(:origin IS NULL OR r.origin = CAST(:origin AS string)) AND " +
           "(:destination IS NULL OR r.destination = CAST(:destination AS string))")
    List<Route> findAvailableRoutes(@Param("origin") String origin, @Param("destination") String destination);
}
