package br.ufc.quixada.arquitetura.mobisocial.payment.messaging;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publicador de eventos AMQP do container Serviço de Pagamentos (C4 Nível 3/4, ADR 02).
 *
 * <p>Envia o evento {@link PaymentProcessedEvent} para a fila {@code notifications.dispatch}
 * do RabbitMQ após o processamento financeiro da corrida.
 */
@Component
public class PaymentEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String notificationsDispatchQueue;

    public PaymentEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${mobisocial.rabbitmq.queues.notifications-dispatch}") String notificationsDispatchQueue) {
        this.rabbitTemplate = rabbitTemplate;
        this.notificationsDispatchQueue = notificationsDispatchQueue;
    }

    /**
     * Publica o evento de pagamento processado na fila de disparo de notificações.
     */
    public void publishPaymentProcessed(PaymentProcessedEvent event) {
        LOGGER.info(
                "Publicando PaymentProcessedEvent na fila {}: paymentId={}, rideId={}, status={}.",
                notificationsDispatchQueue,
                event.paymentId(),
                event.rideId(),
                event.status());
        rabbitTemplate.convertAndSend(notificationsDispatchQueue, event);
    }
}
