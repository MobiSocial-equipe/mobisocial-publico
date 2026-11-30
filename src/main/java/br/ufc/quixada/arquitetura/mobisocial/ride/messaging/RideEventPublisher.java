package br.ufc.quixada.arquitetura.mobisocial.ride.messaging;

import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Publicador de eventos AMQP para o container Serviço de Rotas e Corridas (C4 Nível 3, ADR 02).
 * Envia o evento {@link RideScheduledEvent} para a fila {@code payments.process} do RabbitMQ.
 */
@Component
public class RideEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String paymentsProcessQueue;

    public RideEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${mobisocial.rabbitmq.queues.payments-process}") String paymentsProcessQueue) {
        this.rabbitTemplate = rabbitTemplate;
        this.paymentsProcessQueue = paymentsProcessQueue;
    }

    /**
     * Publica o evento de corrida agendada na fila de processamento de pagamentos.
     */
    public void publishRideScheduled(RideScheduledEvent event) {
        rabbitTemplate.convertAndSend(paymentsProcessQueue, event);
    }
}
