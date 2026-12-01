package br.ufc.quixada.arquitetura.mobisocial.notification.repository;

import br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório Spring Data JPA para persistência do histórico do Serviço de Notificações (C4 Nível 3, ADR 03).
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    /**
     * Busca uma notificação pelo identificador do evento de origem para garantir idempotência (ADR 02).
     */
    Optional<Notification> findByEventId(UUID eventId);

    /**
     * Busca as notificações enviadas ao destinatário (passageiro ou motorista) informado.
     */
    List<Notification> findByRecipientId(UUID recipientId);

    /**
     * Busca as notificações associadas à corrida informada.
     */
    List<Notification> findByRideId(UUID rideId);
}
