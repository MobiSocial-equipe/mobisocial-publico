package br.ufc.quixada.arquitetura.mobisocial.notification.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NotificationTest {

    @Test
    void shouldExposeNotificationGettersAndSetters() {
        Notification notification = new Notification();
        UUID id = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        UUID rideId = UUID.randomUUID();
        LocalDateTime sentAt = LocalDateTime.of(2026, 11, 30, 12, 0);

        assertNull(notification.getId());
        notification.setId(id);
        notification.setEventId(eventId);
        notification.setRecipientId(recipientId);
        notification.setRideId(rideId);
        notification.setMessage("Pagamento aprovado para a corrida.");
        notification.setSentAt(sentAt);

        assertEquals(id, notification.getId());
        assertEquals(eventId, notification.getEventId());
        assertEquals(recipientId, notification.getRecipientId());
        assertEquals(rideId, notification.getRideId());
        assertEquals("Pagamento aprovado para a corrida.", notification.getMessage());
        assertEquals(sentAt, notification.getSentAt());
    }

    @Test
    void shouldMapEntityToNotificationsSchema() {
        assertTrue(Notification.class.isAnnotationPresent(Entity.class));
        Table table = Notification.class.getAnnotation(Table.class);

        assertNotNull(table);
        assertEquals("notifications", table.name());
        assertEquals("notifications", table.schema());
    }

    @Test
    void shouldGenerateUuidWithoutServiceAssigningId() throws NoSuchFieldException {
        Field id = Notification.class.getDeclaredField("id");
        GeneratedValue generatedValue = id.getAnnotation(GeneratedValue.class);

        assertEquals(UUID.class, id.getType());
        assertTrue(id.isAnnotationPresent(Id.class));
        assertNotNull(generatedValue);
        assertEquals(GenerationType.UUID, generatedValue.strategy());
    }

    @ParameterizedTest
    @CsvSource({"id,id", "recipientId,recipient_id", "rideId,ride_id", "message,message", "sentAt,sent_at"})
    void shouldMapRequiredColumnsInSnakeCase(String fieldName, String columnName) throws NoSuchFieldException {
        Column column = Notification.class.getDeclaredField(fieldName).getAnnotation(Column.class);

        assertNotNull(column);
        assertEquals(columnName, column.name());
        assertFalse(column.nullable());
    }

    @Test
    void shouldLimitMessageToMigrationLength() throws NoSuchFieldException {
        Column message = Notification.class.getDeclaredField("message").getAnnotation(Column.class);

        assertEquals(500, message.length());
        assertEquals(LocalDateTime.class, Notification.class.getDeclaredField("sentAt").getType());
    }

    @Test
    void shouldMapEventIdAsUniqueNullableColumn() throws NoSuchFieldException {
        Column eventId = Notification.class.getDeclaredField("eventId").getAnnotation(Column.class);

        assertNotNull(eventId);
        assertEquals("event_id", eventId.name());
        assertTrue(eventId.unique());
        assertTrue(eventId.nullable());
    }
}
