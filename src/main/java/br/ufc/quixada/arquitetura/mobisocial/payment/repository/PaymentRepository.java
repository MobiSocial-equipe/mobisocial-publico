package br.ufc.quixada.arquitetura.mobisocial.payment.repository;

import br.ufc.quixada.arquitetura.mobisocial.payment.model.Payment;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório Spring Data JPA para persistência de transações do Serviço de Pagamentos (C4 Nível 3, ADR 03).
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Busca um pagamento pelo identificador da corrida (usado também para garantir idempotência, ADR 02).
     */
    Optional<Payment> findByRideId(UUID rideId);

    /**
     * Verifica se um evento de corrida agendada já teve pagamento processado.
     */
    boolean existsByEventId(UUID eventId);
}
