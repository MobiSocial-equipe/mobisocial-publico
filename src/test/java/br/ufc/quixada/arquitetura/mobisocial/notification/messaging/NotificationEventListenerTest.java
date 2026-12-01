package br.ufc.quixada.arquitetura.mobisocial.notification.messaging;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.notification.service.NotificationService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    private NotificationService notificationService;

    private NotificationEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new NotificationEventListener(notificationService);
    }

    @Test
    void shouldDelegateValidEventToNotificationService() {
        PaymentProcessedEvent event = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("15.00"),
                "APROVADO");

        listener.onPaymentProcessed(event);

        verify(notificationService).sendConfirmation(event);
    }

    @Test
    void shouldIgnoreNullEvent() {
        listener.onPaymentProcessed(null);

        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRethrowWhenNotificationServiceFails() {
        PaymentProcessedEvent event = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("15.00"),
                "APROVADO");

        doThrow(new IllegalStateException("Erro simulado")).when(notificationService).sendConfirmation(event);

        assertThrows(IllegalStateException.class, () -> listener.onPaymentProcessed(event));
    }
}
