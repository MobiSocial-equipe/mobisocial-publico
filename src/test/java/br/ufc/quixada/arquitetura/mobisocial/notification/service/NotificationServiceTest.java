package br.ufc.quixada.arquitetura.mobisocial.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.notification.model.Notification;
import br.ufc.quixada.arquitetura.mobisocial.notification.repository.NotificationRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private JavaMailSender mailSender;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(
                notificationRepository,
                mailSender,
                "noreply@mobisocial.test",
                "destino@mobisocial.test");
    }

    @Test
    void shouldPersistAndSendEmailWhenProcessingNewEvent() {
        PaymentProcessedEvent event = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("12.50"),
                "APROVADO");

        when(notificationRepository.findByEventId(event.eventId())).thenReturn(Optional.empty());
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification saved = notificationService.sendConfirmation(event);

        assertEquals(event.eventId(), saved.getEventId());
        assertEquals(event.passengerId(), saved.getRecipientId());
        assertEquals(event.rideId(), saved.getRideId());
        assertTrue(saved.getMessage().contains("APROVADO"));

        ArgumentCaptor<SimpleMailMessage> mailCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mailCaptor.capture());
        assertEquals("destino@mobisocial.test", mailCaptor.getValue().getTo()[0]);
        assertEquals(saved.getMessage(), mailCaptor.getValue().getText());
    }

    @Test
    void shouldReturnExistingNotificationWithoutResendingEmailOnDuplicateEvent() {
        PaymentProcessedEvent event = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("10.00"),
                "RECUSADO");

        Notification existing = new Notification();
        existing.setId(UUID.randomUUID());
        existing.setEventId(event.eventId());

        when(notificationRepository.findByEventId(event.eventId())).thenReturn(Optional.of(existing));

        Notification result = notificationService.sendConfirmation(event);

        assertSame(existing, result);
        verify(notificationRepository, never()).save(any());
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void shouldPersistDriverNotificationEvenWhenSmtpFails() {
        UUID driverId = UUID.randomUUID();
        UUID rideId = UUID.randomUUID();

        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new MailSendException("SMTP indisponível")).when(mailSender).send(any(SimpleMailMessage.class));

        Notification saved = notificationService.notifyDriver(driverId, rideId, "Novo passageiro embarcado.");

        assertEquals(driverId, saved.getRecipientId());
        assertEquals(rideId, saved.getRideId());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void shouldRejectNullPassengerIdInSendConfirmation() {
        PaymentProcessedEvent invalidEvent = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                new BigDecimal("8.00"),
                "APROVADO");

        when(notificationRepository.findByEventId(invalidEvent.eventId())).thenReturn(Optional.empty());

        assertThrows(NullPointerException.class, () -> notificationService.sendConfirmation(invalidEvent));
        verify(notificationRepository, never()).save(any());
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}
