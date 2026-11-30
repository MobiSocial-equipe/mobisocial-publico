package br.ufc.quixada.arquitetura.mobisocial.payment.service;

import br.ufc.quixada.arquitetura.mobisocial.event.PaymentProcessedEvent;
import br.ufc.quixada.arquitetura.mobisocial.event.RideScheduledEvent;
import br.ufc.quixada.arquitetura.mobisocial.payment.client.PaymentGatewayClient;
import br.ufc.quixada.arquitetura.mobisocial.payment.messaging.PaymentEventPublisher;
import br.ufc.quixada.arquitetura.mobisocial.payment.model.Payment;
import br.ufc.quixada.arquitetura.mobisocial.payment.repository.PaymentRepository;
import br.ufc.quixada.arquitetura.mobisocial.user.model.TariffProfile;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Serviço de negócio responsável pelo cálculo de rateio, aplicação de tarifa social,
 * cobrança no gateway externo, persistência e disparo de evento de pagamento (C4 Nível 3/4, RF04).
 */
@Service
public class PaymentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentService.class);

    public static final BigDecimal BASE_FARE = new BigDecimal("4.00");
    public static final BigDecimal RATE_PER_KM = new BigDecimal("2.00");
    public static final BigDecimal STUDENT_MULTIPLIER = new BigDecimal("0.50");
    public static final BigDecimal SOCIAL_MULTIPLIER = new BigDecimal("0.25");

    public static final String STATUS_APPROVED = "APROVADO";
    public static final String STATUS_DECLINED = "RECUSADO";

    private final PaymentRepository paymentRepository;
    private final PaymentGatewayClient paymentGatewayClient;
    private final PaymentEventPublisher paymentEventPublisher;

    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentGatewayClient paymentGatewayClient,
            PaymentEventPublisher paymentEventPublisher) {
        this.paymentRepository = paymentRepository;
        this.paymentGatewayClient = paymentGatewayClient;
        this.paymentEventPublisher = paymentEventPublisher;
    }

    /**
     * Processa o pagamento de uma corrida agendada de forma idempotente (ADR 02).
     *
     * <p>Caso a corrida já possua um pagamento registrado, o evento duplicado é ignorado
     * sem nova cobrança nem republicação de evento.
     */
    @Transactional
    public Payment processPayment(RideScheduledEvent event) {
        if (event == null || event.rideId() == null) {
            throw new IllegalArgumentException("Evento de corrida agendada inválido: rideId é obrigatório.");
        }
        if (event.passengerId() == null) {
            throw new IllegalArgumentException("Evento de corrida agendada inválido: passengerId é obrigatório.");
        }
        if (event.paymentMethod() == null || event.paymentMethod().isBlank()) {
            throw new IllegalArgumentException("Evento de corrida agendada inválido: paymentMethod é obrigatório.");
        }

        String paymentMethod = event.paymentMethod().trim();

        Optional<Payment> existingPayment = paymentRepository.findByRideId(event.rideId());
        if (existingPayment.isPresent()) {
            LOGGER.info(
                    "Pagamento já processado anteriormente para rideId={} (eventId={}). Ignorando duplicidade.",
                    event.rideId(),
                    event.eventId());
            return existingPayment.get();
        }

        BigDecimal finalAmount = calculateFare(
                event.tariffProfile(),
                event.sharedRide(),
                event.distanceKm(),
                event.passengerCount());

        boolean approved = paymentGatewayClient.charge(finalAmount, paymentMethod);
        String status = approved ? STATUS_APPROVED : STATUS_DECLINED;

        Payment payment = new Payment(
                UUID.randomUUID(),
                event.rideId(),
                event.passengerId(),
                event.eventId(),
                finalAmount,
                paymentMethod,
                status,
                LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);

        LOGGER.info(
                "Pagamento persistido: paymentId={}, rideId={}, valor=R${}, status={}.",
                savedPayment.getId(),
                savedPayment.getRideId(),
                savedPayment.getFinalAmount(),
                savedPayment.getStatus());

        PaymentProcessedEvent processedEvent = PaymentProcessedEvent.of(
                savedPayment.getId(),
                savedPayment.getRideId(),
                savedPayment.getPassengerId(),
                savedPayment.getFinalAmount(),
                savedPayment.getStatus());

        publishAfterCommit(processedEvent);
        return savedPayment;
    }

    /**
     * Calcula a tarifa final aplicando bandeirada + distância, rateio em corrida compartilhada
     * e desconto conforme o perfil tarifário ({@code COMMON}, {@code STUDENT}, {@code SOCIAL}).
     */
    public BigDecimal calculateFare(
            TariffProfile tariffProfile,
            boolean sharedRide,
            BigDecimal distanceKm,
            int passengerCount) {
        if (distanceKm == null || distanceKm.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Distância da corrida deve ser maior ou igual a zero.");
        }

        BigDecimal totalFare = BASE_FARE.add(distanceKm.multiply(RATE_PER_KM));

        if (sharedRide && passengerCount > 1) {
            totalFare = totalFare.divide(BigDecimal.valueOf(passengerCount), 4, RoundingMode.HALF_UP);
        }

        TariffProfile effectiveProfile = tariffProfile != null ? tariffProfile : TariffProfile.COMMON;
        BigDecimal discountedFare = switch (effectiveProfile) {
            case STUDENT -> totalFare.multiply(STUDENT_MULTIPLIER);
            case SOCIAL -> totalFare.multiply(SOCIAL_MULTIPLIER);
            case COMMON -> totalFare;
        };

        return discountedFare.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Publica o evento somente após o commit da transação do banco (mitigação de gravação dupla, ADR 02).
     */
    private void publishAfterCommit(PaymentProcessedEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    paymentEventPublisher.publishPaymentProcessed(event);
                }
            });
        } else {
            paymentEventPublisher.publishPaymentProcessed(event);
        }
    }
}
