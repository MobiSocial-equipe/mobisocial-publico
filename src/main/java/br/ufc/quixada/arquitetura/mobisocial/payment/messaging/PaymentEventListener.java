package br.ufc.quixada.arquitetura.mobisocial.payment.messaging;

import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import br.ufc.quixada.arquitetura.mobisocial.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor AMQP do container Serviço de Pagamentos (C4 Nível 3/4, ADR 02).
 *
 * <p>Consome eventos {@link RideScheduledEvent} da fila {@code payments.process}
 * e aciona o processamento financeiro no {@link PaymentService}.
 */
@Component
public class PaymentEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentEventListener.class);

    private final PaymentService paymentService;

    public PaymentEventListener(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Recebe um evento de corrida agendada da fila {@code payments.process} e delega o pagamento.
     */
    @RabbitListener(queues = "${mobisocial.rabbitmq.queues.payments-process}")
    public void onRideScheduled(RideScheduledEvent event) {
        LOGGER.info(
                "RideScheduledEvent recebido da fila payments.process: eventId={}, rideId={}, passengerId={}, perfil={}, compartilhada={}.",
                event.eventId(),
                event.rideId(),
                event.passengerId(),
                event.tariffProfile(),
                event.sharedRide());

        paymentService.processPayment(event);
    }
}
