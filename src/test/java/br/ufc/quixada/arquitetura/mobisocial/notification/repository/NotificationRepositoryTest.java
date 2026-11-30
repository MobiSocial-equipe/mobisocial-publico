package br.ufc.quixada.arquitetura.mobisocial.notification.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Testes com o PostgreSQL configurado em application.properties (Docker Compose).
 * O Flyway cria as tabelas; o Hibernate apenas valida o mapeamento. Cada teste sofre rollback.
 */
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.jpa.properties.hibernate.check_nullability=false",
        "spring.flyway.enabled=true"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldGenerateIdWhenSavingNotification() {
        Notification notification = notification(UUID.randomUUID(), UUID.randomUUID());
        assertNull(notification.getId());

        Notification saved = notificationRepository.saveAndFlush(notification);
        UUID id = saved.getId();
        assertNotNull(id);
        entityManager.clear();

        assertTrue(notificationRepository.findById(id).isPresent());
    }

    @Test
    void shouldFindOnlyNotificationsForPassenger() {
        UUID passengerId = UUID.randomUUID();
        Notification first = notificationRepository.save(notification(passengerId, UUID.randomUUID()));
        Notification second = notificationRepository.save(notification(passengerId, UUID.randomUUID()));
        notificationRepository.save(notification(UUID.randomUUID(), first.getRideId()));
        notificationRepository.flush();
        entityManager.clear();

        Set<UUID> ids = notificationRepository.findByPassengerId(passengerId).stream()
                .map(Notification::getId).collect(Collectors.toSet());

        assertEquals(Set.of(first.getId(), second.getId()), ids);
        assertTrue(notificationRepository.findByPassengerId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindOnlyNotificationsForRide() {
        UUID rideId = UUID.randomUUID();
        Notification first = notificationRepository.save(notification(UUID.randomUUID(), rideId));
        Notification second = notificationRepository.save(notification(UUID.randomUUID(), rideId));
        notificationRepository.save(notification(first.getPassengerId(), UUID.randomUUID()));
        notificationRepository.flush();
        entityManager.clear();

        Set<UUID> ids = notificationRepository.findByRideId(rideId).stream()
                .map(Notification::getId).collect(Collectors.toSet());

        assertEquals(Set.of(first.getId(), second.getId()), ids);
        assertTrue(notificationRepository.findByRideId(UUID.randomUUID()).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"passengerId", "rideId", "message", "sentAt"})
    void shouldRejectNullRequiredColumnInPostgresql(String fieldName) throws ReflectiveOperationException {
        Notification notification = notification(UUID.randomUUID(), UUID.randomUUID());
        Field field = Notification.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(notification, null);

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class, () -> notificationRepository.saveAndFlush(notification));

        SQLException cause = assertInstanceOf(SQLException.class, exception.getMostSpecificCause());
        assertEquals("23502", cause.getSQLState()); // NOT NULL verificado pelo PostgreSQL.
    }

    @Test
    void shouldPersistNotificationUsingNotificationServiceContract() {
        UUID recipientId = UUID.randomUUID();
        UUID rideId = UUID.randomUUID();
        String message = "Pagamento APROVADO para a corrida " + rideId + ".";

        // Mesmo contrato de construção usado por NotificationService.persistNotification, sem setId.
        Notification notification = new Notification();
        notification.setPassengerId(recipientId);
        notification.setRideId(rideId);
        notification.setMessage(message);
        notification.setSentAt(LocalDateTime.now());
        LocalDateTime sentAt = notification.getSentAt();

        Notification saved = notificationRepository.save(notification);
        notificationRepository.flush();
        assertNotNull(saved.getId());
        entityManager.clear();

        Notification reloaded = notificationRepository.findById(saved.getId()).orElseThrow();
        assertEquals(recipientId, reloaded.getPassengerId());
        assertEquals(rideId, reloaded.getRideId());
        assertEquals(message, reloaded.getMessage());
        // TIMESTAMP do PostgreSQL tem precisão de microssegundos.
        assertTrue(java.time.Duration.between(sentAt, reloaded.getSentAt()).abs().toNanos() < 1000);
    }

    @Test
    void shouldPersistMessageWithFiveHundredCharacters() {
        Notification notification = notification(UUID.randomUUID(), UUID.randomUUID());
        notification.setMessage("a".repeat(500));

        Notification saved = notificationRepository.saveAndFlush(notification);
        entityManager.clear();

        assertEquals(notification.getMessage(), notificationRepository.findById(saved.getId()).orElseThrow().getMessage());
    }

    @Test
    void shouldRejectMessageExceedingMigrationLength() {
        Notification notification = notification(UUID.randomUUID(), UUID.randomUUID());
        notification.setMessage("a".repeat(501));

        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class, () -> notificationRepository.saveAndFlush(notification));

        SQLException cause = assertInstanceOf(SQLException.class, exception.getMostSpecificCause());
        assertEquals("22001", cause.getSQLState()); // VARCHAR(500) verificado pelo PostgreSQL.
    }

    private Notification notification(UUID passengerId, UUID rideId) {
        Notification notification = new Notification();
        notification.setPassengerId(passengerId);
        notification.setRideId(rideId);
        notification.setMessage("Pagamento aprovado para a corrida.");
        notification.setSentAt(LocalDateTime.of(2026, 11, 30, 12, 0));
        return notification;
    }
}
