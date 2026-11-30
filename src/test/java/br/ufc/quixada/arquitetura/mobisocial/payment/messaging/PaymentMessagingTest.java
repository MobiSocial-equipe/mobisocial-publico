package br.ufc.quixada.arquitetura.mobisocial.payment.messaging;

import static org.mockito.Mockito.verify;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import br.ufc.quixada.arquitetura.mobisocial.payment.service.PaymentService;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
class PaymentMessagingTest {

    @Mock
    private PaymentService paymentService;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void shouldDelegateRideScheduledEventToPaymentService() {
        PaymentEventListener listener = new PaymentEventListener(paymentService);
        RideScheduledEvent event = RideScheduledEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                TariffProfile.SOCIAL,
                true,
                3,
                "VOUCHER_SOCIAL",
                new BigDecimal("8.00"));

        listener.onRideScheduled(event);

        verify(paymentService).processPayment(event);
    }

    @Test
    void shouldPublishPaymentProcessedEventToNotificationsQueue() {
        PaymentEventPublisher publisher = new PaymentEventPublisher(rabbitTemplate, "notifications.dispatch");
        PaymentProcessedEvent event = PaymentProcessedEvent.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("6.00"),
                PaymentService.STATUS_APPROVED);

        publisher.publishPaymentProcessed(event);

        verify(rabbitTemplate).convertAndSend("notifications.dispatch", event);
    }
}
