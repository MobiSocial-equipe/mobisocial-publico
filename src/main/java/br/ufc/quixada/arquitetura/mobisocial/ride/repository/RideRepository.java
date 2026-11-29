package br.ufc.quixada.arquitetura.mobisocial.ride.repository;

import br.ufc.quixada.arquitetura.mobisocial.ride.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositório JPA para a entidade {@link Ride} no schema {@code rides} (C4 Nível 3).
 */
@Repository
public interface RideRepository extends JpaRepository<Ride, UUID> {

    List<Ride> findByPassengerId(UUID passengerId);

    List<Ride> findByRouteId(UUID routeId);
}
