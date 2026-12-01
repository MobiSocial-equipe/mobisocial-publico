package br.ufc.quixada.arquitetura.mobisocial.notification.messaging;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor AMQP do Serviço de Notificações responsável por processar eventos da fila {@code notifications.dispatch}.
 */
@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Consome {@link PaymentProcessedEvent} da fila configurada e delega o envio da confirmação ao serviço de negócio.
     *
     * @param event evento de pagamento processado recebido via RabbitMQ
     */
    @RabbitListener(queues = "${mobisocial.rabbitmq.queues.notifications-dispatch}")
    public void onPaymentProcessed(PaymentProcessedEvent event) {
        if (event == null) {
            log.warn("Evento PaymentProcessedEvent nulo recebido da fila notifications.dispatch; mensagem ignorada.");
            return;
        }

        log.info(
                "Recebido PaymentProcessedEvent: eventId={}, paymentId={}, rideId={}, passengerId={}, status={}",
                event.eventId(),
                event.paymentId(),
                event.rideId(),
                event.passengerId(),
                event.status());

        try {
            notificationService.sendConfirmation(event);
        } catch (RuntimeException ex) {
            log.error(
                    "Falha ao processar notificação do evento: eventId={}, rideId={}, paymentId={}",
                    event.eventId(),
                    event.rideId(),
                    event.paymentId(),
                    ex);
            throw ex;
        }
    }
}
